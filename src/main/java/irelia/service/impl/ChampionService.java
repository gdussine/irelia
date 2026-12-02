package irelia.service.impl;

import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaContext;
import irelia.api.ChampionAPI;
import irelia.data.champion.ChampionRotation;
import irelia.request.core.RiotRequest;
import irelia.service.RateLimitedRiotService;

public class ChampionService extends RateLimitedRiotService implements ChampionAPI{

	public ChampionService(IreliaContext context) {
		super(context);
	}

    private final static String ROTATIONS = "lol/platform/v3/champion-rotations";

    @Override
    public CompletableFuture<ChampionRotation> rotations() {
        TypeReference<ChampionRotation> type = new TypeReference<ChampionRotation>() {};
        RiotRequest<ChampionRotation> request = this.createAPIRequest(type, context.platform(), ROTATIONS);
        return getRiotObject(request);
    }

}
