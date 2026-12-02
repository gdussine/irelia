package irelia.request.dispatch;

import java.net.http.HttpHeaders;
import java.net.http.HttpResponse;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongSupplier;

import org.slf4j.Logger;

import irelia.core.IreliaException;
import irelia.core.IreliaLogger;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotResponse;
import irelia.request.rate.RateLimiter;

/**
 * Sends requests without blocking any thread on a response.
 * <p>
 * Riot API requests go through a FIFO lane per (host, endpoint). A lane sends
 * its head request as soon as both its method limiter and the application
 * limiter of its host allow it, so many requests can be in flight at once.
 * When a limit is reached, the lane schedules itself to drain again when it
 * expires. Responses update the limiters (limits, counts, 429 Retry-After).
 * Other requests (DDragon, CommunityDragon...) are sent directly.
 */
public class IreliaDispatcher {

	private static final String RETRY_AFTER_HEADER = "Retry-After";
	private static final String RATE_LIMIT_TYPE_HEADER = "X-Rate-Limit-Type";
	private static final long DEFAULT_RETRY_AFTER_MS = 1000;
	private static final int TOO_MANY_REQUESTS = 429;

	private final HttpTransport transport;
	private final LongSupplier clock;
	private final ScheduledExecutorService scheduler;
	private final Logger log = IreliaLogger.LIMITER.logger(getClass());

	private final Map<String, RateLimiter> appLimiters = new ConcurrentHashMap<>();
	private final Map<String, Lane> lanes = new ConcurrentHashMap<>();

	private boolean stopped = false; // guarded by this

	private class Lane {
		final String name;
		final RateLimiter app;
		final RateLimiter method;
		final Deque<RiotRequest<?>> pending = new ArrayDeque<>(); // guarded by dispatcher
		ScheduledFuture<?> timer; // guarded by dispatcher

		Lane(String name, RateLimiter app) {
			this.name = name;
			this.app = app;
			this.method = RateLimiter.method(name);
		}
	}

	public IreliaDispatcher(HttpTransport transport) {
		this(transport, System::currentTimeMillis);
	}

	public IreliaDispatcher(HttpTransport transport, LongSupplier clock) {
		this.transport = transport;
		this.clock = clock;
		AtomicInteger n = new AtomicInteger();
		this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
			Thread t = new Thread(r, "IreliaScheduler-%d".formatted(n.incrementAndGet()));
			t.setDaemon(true);
			return t;
		});
	}

	public <X> void submit(RiotRequest<X> request) {
		if (!request.getRequestType().isRiotAPI()) {
			synchronized (this) {
				if (stopped) {
					request.getFuture().completeExceptionally(IreliaException.stopped(request));
					return;
				}
			}
			send(request, null);
			return;
		}
		String host = request.getRequest().uri().getHost();
		RateLimiter app = appLimiters.computeIfAbsent(host, h -> RateLimiter.application("app[" + h + "]"));
		Lane lane = lanes.computeIfAbsent(host + "/" + request.getEndpoint(),
				k -> new Lane("method[" + host + "/" + request.getEndpoint() + "]", app));
		synchronized (this) {
			if (stopped) {
				request.getFuture().completeExceptionally(IreliaException.stopped(request));
				return;
			}
			lane.pending.addLast(request);
		}
		drain(lane);
	}

	private void drain(Lane lane) {
		List<RiotRequest<?>> ready = new ArrayList<>();
		List<RiotRequest<?>> failed = new ArrayList<>();
		RuntimeException error = null;
		synchronized (this) {
			while (!stopped && !lane.pending.isEmpty()) {
				long now = clock.getAsLong();
				long wait;
				try {
					wait = Math.max(lane.method.waitTime(now), lane.app.waitTime(now));
				} catch (RuntimeException e) {
					// Never leave a request stuck in its lane: fail it and go on.
					error = e;
					failed.add(lane.pending.pollFirst());
					continue;
				}
				if (wait > 0) {
					schedule(lane, wait);
					break;
				}
				lane.method.record(now);
				lane.app.record(now);
				ready.add(lane.pending.pollFirst());
			}
		}
		if (error != null)
			log.error("Rate limiting of %s failed".formatted(lane.name), error);
		for (RiotRequest<?> request : failed)
			request.getFuture().completeExceptionally(IreliaException.requestFailed(request, error));
		for (RiotRequest<?> request : ready)
			send(request, lane);
	}

	// guarded by this
	private void schedule(Lane lane, long wait) {
		if (lane.timer != null)
			return;
		log.debug("{} waits {} ms ({} pending)", lane.name, wait, lane.pending.size());
		lane.timer = scheduler.schedule(() -> {
			synchronized (this) {
				lane.timer = null;
			}
			drain(lane);
		}, wait, TimeUnit.MILLISECONDS);
	}

	private <X> void send(RiotRequest<X> request, Lane lane) {
		log.debug("Request \"{}\" send", request);
		CompletableFuture<HttpResponse<byte[]>> response;
		try {
			response = transport.send(request.getRequest());
		} catch (Exception e) {
			response = CompletableFuture.failedFuture(e);
		}
		response.whenComplete((httpResponse, ex) -> {
			try {
				if (lane != null)
					onResponse(lane, httpResponse);
			} catch (Exception e) {
				log.warn("Rate limits of \"%s\" could not be updated".formatted(request), e);
			}
			if (ex != null)
				request.getFuture().completeExceptionally(IreliaException.requestFailed(request, ex));
			else
				request.getFuture().complete(new RiotResponse<>(request, httpResponse));
		});
	}

	private void onResponse(Lane lane, HttpResponse<byte[]> response) {
		if (response == null) {
			lane.app.release();
			lane.method.release();
			return;
		}
		long now = clock.getAsLong();
		HttpHeaders headers = response.headers();
		lane.app.update(headers, now);
		lane.method.update(headers, now);
		if (response.statusCode() == TOO_MANY_REQUESTS) {
			long until = now + retryAfterMillis(headers);
			String type = headers.firstValue(RATE_LIMIT_TYPE_HEADER).orElse("");
			log.warn("429 on {} (type \"{}\"), blocked for {} ms", lane.name, type, until - now);
			if (type.equalsIgnoreCase("application"))
				lane.app.blockUntil(until);
			else if (type.equalsIgnoreCase("method"))
				lane.method.blockUntil(until);
		}
	}

	private static long retryAfterMillis(HttpHeaders headers) {
		try {
			return headers.firstValue(RETRY_AFTER_HEADER)
					.map(value -> Long.parseLong(value.trim()) * 1000)
					.filter(value -> value >= 0)
					.orElse(DEFAULT_RETRY_AFTER_MS);
		} catch (NumberFormatException e) {
			return DEFAULT_RETRY_AFTER_MS;
		}
	}

	/** Fails every request not sent yet. Requests in flight are failed by the HTTP client shutdown. */
	public void stop() {
		List<RiotRequest<?>> toFail = new ArrayList<>();
		synchronized (this) {
			if (stopped)
				return;
			stopped = true;
			for (Lane lane : lanes.values()) {
				toFail.addAll(lane.pending);
				lane.pending.clear();
				if (lane.timer != null)
					lane.timer.cancel(false);
			}
		}
		scheduler.shutdownNow();
		for (RiotRequest<?> request : toFail)
			request.getFuture().completeExceptionally(IreliaException.stopped(request));
		log.debug("Dispatcher stopped ({} pending requests failed)", toFail.size());
	}

	public synchronized boolean isStopped() {
		return stopped;
	}

	public synchronized int pendingCount() {
		return lanes.values().stream().mapToInt(lane -> lane.pending.size()).sum();
	}
}
