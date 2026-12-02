package irelia.core;

import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletionException;

import org.slf4j.Logger;

import irelia.api.RiotAPI;
import irelia.request.dispatch.HttpTransport;
import irelia.request.dispatch.IreliaDispatcher;
import irelia.service.RiotServices;
import irelia.service.impl.AccountService;
import irelia.service.impl.ChampionService;
import irelia.service.impl.CommunityService;
import irelia.service.impl.DDragonService;
import irelia.service.impl.LeagueService;
import irelia.service.impl.MasteryService;
import irelia.service.impl.MatchServices;
import irelia.service.impl.SpectatorService;
import irelia.service.impl.StatusService;
import irelia.service.impl.SummonerService;

/**
 * Entry point of the library.
 *
 * <pre>
 * try (Irelia irelia = Irelia.builder(ApiKey.load()).platform(Platform.EUW1).locale(Locale.FRANCE).build().start()) {
 * 	Account account = irelia.account().byRiotId("Name#TAG").join();
 * }
 * </pre>
 *
 * Lifecycle: {@code NEW -> RUNNING -> STOPPED}. A stopped instance cannot be
 * restarted (its HTTP client is closed): build a new one.
 */
public class Irelia implements RiotAPI, AutoCloseable {

	public enum State {
		NEW, RUNNING, STOPPED
	}

	public static final class Builder {

		private final String key;
		private Platform platform;
		private Locale locale = Locale.US;
		private Duration requestTimeout = IreliaContext.DEFAULT_REQUEST_TIMEOUT;
		private boolean checkConnectionOnStart = true;
		private HttpTransport transport;

		private Builder(String key) {
			this.key = key;
		}

		/** Required. */
		public Builder platform(Platform platform) {
			this.platform = platform;
			return this;
		}

		/** Default: {@link Locale#US}. */
		public Builder locale(Locale locale) {
			this.locale = locale;
			return this;
		}

		/** Timeout of each HTTP request. Default: 10 seconds. */
		public Builder requestTimeout(Duration requestTimeout) {
			this.requestTimeout = requestTimeout;
			return this;
		}

		/** Whether {@link Irelia#start()} checks the key against the status API. Default: true. */
		public Builder checkConnectionOnStart(boolean checkConnectionOnStart) {
			this.checkConnectionOnStart = checkConnectionOnStart;
			return this;
		}

		/** Replaces the HTTP client, e.g. by a fake one in tests. */
		public Builder transport(HttpTransport transport) {
			this.transport = transport;
			return this;
		}

		/** Validates the configuration and builds a {@link State#NEW} instance. */
		public Irelia build() {
			return new Irelia(validated());
		}

		private Builder validated() {
			ApiKey.validate(key);
			Objects.requireNonNull(platform, "platform is required");
			Objects.requireNonNull(locale, "locale is required");
			Objects.requireNonNull(requestTimeout, "requestTimeout is required");
			if (requestTimeout.isNegative() || requestTimeout.isZero())
				throw new IllegalArgumentException("requestTimeout must be positive");
			return this;
		}
	}

	public static Builder builder(String key) {
		return new Builder(key);
	}

	private State state = State.NEW; // guarded by this

	private final HttpClient http;
	private final IreliaDispatcher dispatcher;
	private final IreliaContext context;
	private final RiotServices services;
	private final boolean checkConnectionOnStart;

	private final Logger log;

	/** Shortcut for {@code Irelia.builder(key).platform(platform).locale(locale).build()}. */
	public Irelia(String key, Platform platform, Locale locale) {
		this(builder(key).platform(platform).locale(locale).validated());
	}

	private Irelia(Builder builder) {
		this.log = IreliaLogger.CORE.logger(getClass());
		this.http = HttpClient.newBuilder().version(Version.HTTP_2).followRedirects(Redirect.NORMAL).build();
		HttpTransport transport = builder.transport != null ? builder.transport
				: request -> http.sendAsync(request, BodyHandlers.ofByteArray());
		this.dispatcher = new IreliaDispatcher(transport);
		this.context = new IreliaContext(builder.key, builder.platform, builder.locale, builder.requestTimeout,
				dispatcher);
		this.services = new RiotServices(context);
		this.checkConnectionOnStart = builder.checkConnectionOnStart;
	}

	/**
	 * Starts the services and, unless disabled, checks the connection. If the
	 * startup fails the instance stays {@link State#NEW} and can be started again.
	 */
	public synchronized Irelia start() throws IreliaException {
		switch (state) {
		case RUNNING:
			this.log.warn("Irelia is already running.");
			return this;
		case STOPPED:
			throw IreliaException.alreadyStopped();
		case NEW:
			break;
		}
		this.services.start();
		if (checkConnectionOnStart) {
			try {
				this.status().platformData().join();
			} catch (CompletionException e) {
				throw IreliaException.failedStart(e.getCause() != null ? e.getCause() : e);
			}
		}
		this.state = State.RUNNING;
		this.log.debug("Irelia started.");
		return this;
	}

	/**
	 * Stops the services, fails the pending requests and closes the HTTP client.
	 * Also releases a never started instance. Calling it again does nothing.
	 */
	public synchronized void stop() throws IreliaException {
		if (state == State.STOPPED) {
			this.log.debug("Irelia is already stopped.");
			return;
		}
		this.log.debug("Irelia stopping.");
		this.state = State.STOPPED;
		this.services.stop();
		this.dispatcher.stop();
		this.http.shutdown();
		try {
			if (!this.http.awaitTermination(Duration.ofSeconds(5)))
				this.http.shutdownNow();
		} catch (InterruptedException e) {
			this.http.shutdownNow();
			Thread.currentThread().interrupt();
		}
	}

	/** Same as {@link #stop()}, for try-with-resources. */
	@Override
	public void close() {
		stop();
	}

	public synchronized boolean isRunning() {
		return state == State.RUNNING;
	}

	public synchronized State getState() {
		return state;
	}

	public IreliaDispatcher getDispatcher() {
		return dispatcher;
	}

	public IreliaContext getContext() {
		return context;
	}

	public String getKey() {
		return context.key();
	}

	public Region getRegion() {
		return context.region();
	}

	public Platform getPlatform() {
		return context.platform();
	}

	public HttpClient getHttp() {
		return http;
	}

	public Locale getLocale() {
		return context.locale();
	}

	public String getLang() {
		return context.lang();
	}

	@Override
	public AccountService account() {
		return services.account();
	}

	@Override
	public DDragonService ddragon() {
		return services.ddragon();
	}

	@Override
	public LeagueService league() {
		return services.league();
	}

	@Override
	public SpectatorService spectator() {
		return services.spectator();
	}

	@Override
	public SummonerService summoner() {
		return services.summoner();
	}

	@Override
	public MatchServices match() {
		return services.match();
	}

	@Override
	public StatusService status() {
		return services.status();
	}

	public CommunityService community() {
		return services.community();
	}

	@Override
	public ChampionService champion() {
		return services.champion();
	}

	@Override
	public MasteryService mastery() {
		return services.mastery();
	}

}
