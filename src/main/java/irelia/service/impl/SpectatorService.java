package irelia.service.impl;

import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaContext;
import irelia.api.SpectatorAPI;
import irelia.data.spectator.CurrentGameInfo;
import irelia.request.core.RiotRequest;
import irelia.service.RateLimitedRiotService;

public class SpectatorService extends RateLimitedRiotService implements SpectatorAPI{

	public SpectatorService(IreliaContext context) {
		super(context);
	}

	private final static String BY_PUUID_URI = "lol/spectator/v5/active-games/by-summoner/%s";

	public CompletableFuture<CurrentGameInfo> byPuuid(String puuid) {
		TypeReference<CurrentGameInfo> type = new TypeReference<CurrentGameInfo>() {
		};
		RiotRequest<CurrentGameInfo> request = this.createAPIRequest(type, context.platform(), BY_PUUID_URI, puuid);
		return getRiotObject(request);
	}


}
