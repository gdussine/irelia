package irelia.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.api.CommunityAPI;
import irelia.core.IreliaContext;
import irelia.data.community.QueueInfo;
import irelia.request.core.RiotRequest;
import irelia.service.RiotService;

public class CommunityService extends RiotService implements CommunityAPI {

	public CommunityService(IreliaContext context) {
		super(context);
	}

    private final static String QUEUE_JSON_URI = "plugins/rcp-be-lol-game-data/global/%s/v1/queues.json";


	@Override
	public CompletableFuture<List<QueueInfo>> queue() {
		TypeReference<List<QueueInfo>> type = new TypeReference<List<QueueInfo>>() {};
		RiotRequest<List<QueueInfo>> request = this.createRawCommunityRequest(type, QUEUE_JSON_URI);
		return getRiotObject(request);
	}

}
