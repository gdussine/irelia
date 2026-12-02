package irelia.core;

import java.time.Duration;
import java.util.Locale;

import irelia.request.dispatch.IreliaDispatcher;

/**
 * What the services need from Irelia, and nothing more: the configuration and
 * the dispatcher sending the requests.
 */
public record IreliaContext(String key, Platform platform, Locale locale, Duration requestTimeout,
		IreliaDispatcher dispatcher) {

	public static final Duration DEFAULT_REQUEST_TIMEOUT = Duration.ofSeconds(10);

	public IreliaContext(String key, Platform platform, Locale locale, IreliaDispatcher dispatcher) {
		this(key, platform, locale, DEFAULT_REQUEST_TIMEOUT, dispatcher);
	}

	/** The regional cluster of the platform, for match-v5. */
	public Region region() {
		return platform.getRegion();
	}

	/** The cluster for account-v1 (no {@code SEA} there). */
	public Region accountRegion() {
		return platform.getAccountRegion();
	}

	/** The locale as a DDragon language, e.g. "fr_FR". */
	public String lang() {
		return locale.getLanguage() + "_" + locale.getCountry();
	}

	@Override
	public String toString() {
		// Never print the API key.
		return "IreliaContext[platform=%s, locale=%s, requestTimeout=%s]".formatted(platform, locale, requestTimeout);
	}
}
