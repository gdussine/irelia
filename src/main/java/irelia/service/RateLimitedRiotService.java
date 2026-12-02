package irelia.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaException;
import irelia.core.Platform;
import irelia.core.Region;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotRequestBuilder;
import irelia.request.core.RiotRequestType;
import irelia.request.queue.IreliaMethodQueue;

public class RateLimitedRiotService extends RiotService {

	private final Map<String, IreliaMethodQueue> methodQueues = new ConcurrentHashMap<>();

	public RateLimitedRiotService() {
	}

	@Override
	protected IreliaMethodQueue getIreliaQueue(String endpoint) {
		return methodQueues.computeIfAbsent(endpoint,
				e -> this.irelia.getQueueManager().start(new IreliaMethodQueue(irelia, e)));
	}

	public void stop() throws IreliaException {
		// The queues threads are interrupted by the queue manager, which fails their pending requests.
		methodQueues.clear();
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
