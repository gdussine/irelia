package irelia.service.impl;

import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaContext;
import irelia.api.StatusAPI;
import irelia.data.status.StatusPlatform;
import irelia.request.core.RiotRequest;
import irelia.service.RateLimitedRiotService;

public class StatusService extends RateLimitedRiotService implements StatusAPI {

	public StatusService(IreliaContext context) {
		super(context);
	}

    private final static String PLATFORM_URI = "lol/status/v4/platform-data";

    @Override
    public CompletableFuture<StatusPlatform> platformData() {
        TypeReference<StatusPlatform> type = new TypeReference<StatusPlatform>() {};
        RiotRequest<StatusPlatform> request = this.createAPIRequest(type, context.platform(), PLATFORM_URI);
        return getRiotObject(request);
    }

    @Override
    public CompletableFuture<Boolean> isUp() {
        TypeReference<StatusPlatform> type = new TypeReference<StatusPlatform>() {};
        RiotRequest<StatusPlatform> request = this.createAPIRequest(type, context.platform(), PLATFORM_URI);
        return getRiotObject(request).handle((platform, t) -> t == null);
    }

}
