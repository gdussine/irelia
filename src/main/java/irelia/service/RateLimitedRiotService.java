package irelia.service;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaContext;
import irelia.core.Platform;
import irelia.core.Region;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotRequestBuilder;
import irelia.request.core.RiotRequestType;

/**
 * Service of the Riot API. Its requests are rate limited by the dispatcher,
 * which recognizes them by their {@link RiotRequestType#API} type.
 */
public class RateLimitedRiotService extends RiotService {

	public RateLimitedRiotService(IreliaContext context) {
		super(context);
	}

	protected <T> RiotRequest<T> createAPIRequest(TypeReference<T> type, Region region, String uri, Object... args) {
		return apiRequest(type, region, uri, args).build();
	}

	protected <T> RiotRequest<T> createAPIRequest(TypeReference<T> type, Platform platform, String uri,
			Object... args) {
		return apiRequest(type, platform, uri, args).build();
	}

	/** A request to complete before building, e.g. with query parameters ({@code addQuery}). */
	protected <T> RiotRequestBuilder<T> apiRequest(TypeReference<T> type, Region region, String uri, Object... args) {
		return requestBuilder(type).setRequestType(RiotRequestType.API).setPlatform(region).setURI(uri, args);
	}

	/** A request to complete before building, e.g. with query parameters ({@code addQuery}). */
	protected <T> RiotRequestBuilder<T> apiRequest(TypeReference<T> type, Platform platform, String uri,
			Object... args) {
		return requestBuilder(type).setRequestType(RiotRequestType.API).setPlatform(platform).setURI(uri, args);
	}
}
