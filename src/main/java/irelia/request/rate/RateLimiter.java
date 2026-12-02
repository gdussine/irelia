package irelia.request.rate;

import java.net.http.HttpHeaders;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Local accounting of one Riot rate limit scope (the application limit of a
 * routing host, or the method limit of an endpoint).
 * <p>
 * The limits are unknown until a first response gives them: meanwhile only one
 * "probe" request is let through at a time. Each response then re-syncs the
 * windows with the limit and count headers. A 429 blocks the limiter until its
 * Retry-After.
 * <p>
 * Times are passed in milliseconds so the class does not depend on a clock.
 */
public class RateLimiter {

	public static final String APP_LIMIT_HEADER = "x-app-rate-limit";
	public static final String APP_COUNT_HEADER = "x-app-rate-limit-count";
	public static final String METHOD_LIMIT_HEADER = "x-method-rate-limit";
	public static final String METHOD_COUNT_HEADER = "x-method-rate-limit-count";

	/** Polling delay while the probe request is in flight. */
	public static final long PROBE_WAIT_MS = 50;
	/** Added to each window to absorb network latency between us and Riot. */
	public static final long MARGIN_MS = 100;

	private final String name;
	private final String limitHeader;
	private final String countHeader;

	private List<RateWindow> windows;
	private String currentLimits;
	private boolean probing;
	private long blockedUntil;

	public RateLimiter(String name, String limitHeader, String countHeader) {
		this.name = name;
		this.limitHeader = limitHeader;
		this.countHeader = countHeader;
	}

	public static RateLimiter application(String name) {
		return new RateLimiter(name, APP_LIMIT_HEADER, APP_COUNT_HEADER);
	}

	public static RateLimiter method(String name) {
		return new RateLimiter(name, METHOD_LIMIT_HEADER, METHOD_COUNT_HEADER);
	}

	/** Milliseconds to wait before a request can be sent, 0 if it can be now. */
	public synchronized long waitTime(long now) {
		long wait = Math.max(0, blockedUntil - now);
		if (windows == null)
			return probing ? Math.max(wait, PROBE_WAIT_MS) : wait;
		for (RateWindow window : windows)
			wait = Math.max(wait, window.waitTime(now));
		return wait;
	}

	/** Records a request sent at {@code now}. */
	public synchronized void record(long now) {
		if (windows == null)
			probing = true;
		else
			for (RateWindow window : windows)
				window.record(now);
	}

	public synchronized void update(HttpHeaders headers, long now) {
		update(headers.firstValue(limitHeader).orElse(null), headers.firstValue(countHeader).orElse(null), now);
	}

	/**
	 * Learns the limits and re-syncs the counts from a response. Missing or
	 * malformed headers keep the previous state.
	 */
	public synchronized void update(String limits, String counts, long now) {
		probing = false;
		List<RiotRequestRate> limitRates = parse(limits, 1);
		List<RiotRequestRate> countRates = parse(counts, 0);
		if (limitRates == null || countRates == null)
			return;
		if (windows == null || !limits.equals(currentLimits)) {
			List<RateWindow> newWindows = new ArrayList<>();
			for (RiotRequestRate rate : limitRates)
				newWindows.add(new RateWindow(rate.getCount(), rate.getTime() * 1000L + MARGIN_MS));
			windows = newWindows;
			currentLimits = limits;
		}
		Map<Integer, Integer> countByDuration = new HashMap<>();
		for (RiotRequestRate rate : countRates)
			countByDuration.put(rate.getTime(), rate.getCount());
		for (int i = 0; i < windows.size(); i++) {
			Integer serverCount = countByDuration.get(limitRates.get(i).getTime());
			if (serverCount != null)
				windows.get(i).sync(serverCount, now);
		}
	}

	/** Called when a request failed without response: lets another probe through. */
	public synchronized void release() {
		probing = false;
	}

	/** Blocks every request until {@code time} (after a 429). */
	public synchronized void blockUntil(long time) {
		blockedUntil = Math.max(blockedUntil, time);
	}

	public synchronized boolean isKnown() {
		return windows != null;
	}

	public String getName() {
		return name;
	}

	/** Parses a header, or returns null if any part is invalid or its count is below {@code minCount}. */
	private static List<RiotRequestRate> parse(String header, int minCount) {
		if (header == null || header.isBlank())
			return null;
		List<RiotRequestRate> result = new ArrayList<>();
		for (String part : header.split(",")) {
			RiotRequestRate rate = new RiotRequestRate(part);
			if (rate.getTime() <= 0 || rate.getCount() < minCount)
				return null;
			result.add(rate);
		}
		return result;
	}

	@Override
	public synchronized String toString() {
		return "%s%s".formatted(name, windows == null ? "[unknown]" : windows.toString());
	}
}
