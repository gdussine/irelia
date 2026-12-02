package irelia.service;

import com.fasterxml.jackson.core.type.TypeReference;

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

	public RateLimitedRiotService() {
	}

	protected <T> RiotRequest<T> createAPIRequest(TypeReference<T> type, Region region, String uri, Object... args) {
		return new RiotRequestBuilder<T>(irelia, type).setRequestType(RiotRequestType.API).setPlatform(region)
				.setURI(uri, args).build();
	}

	protected <T> RiotRequest<T> createAPIRequest(TypeReference<T> type, Platform platform, String uri,
			Object... args) {
		return new RiotRequestBuilder<T>(irelia, type).setRequestType(RiotRequestType.API).setPlatform(platform)
				.setURI(uri, args).build();
	}
}
