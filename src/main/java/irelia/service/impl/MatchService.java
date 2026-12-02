package irelia.service.impl;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.api.MatchAPI;
import irelia.core.IreliaContext;
import irelia.data.match.Match;
import irelia.data.match.MatchQuery;
import irelia.request.core.RiotRequest;
import irelia.service.RateLimitedRiotService;

public class MatchService extends RateLimitedRiotService implements MatchAPI {

	private final static String BY_PUUID_URI = "lol/match/v5/matches/by-puuid/%s/ids";
	private final static String BY_ID_URI = "lol/match/v5/matches/%s";

	public MatchService(IreliaContext context) {
		super(context);
	}

	@Override
	public CompletableFuture<List<String>> byPuuid(String puuid, MatchQuery query) {
		TypeReference<List<String>> type = new TypeReference<List<String>>() {
		};
		RiotRequest<List<String>> request = this.apiRequest(type, context.region(), BY_PUUID_URI, puuid)
				.addQuery(query.parameters()).build();
		return getRiotObject(request);
	}

	@Override
	public CompletableFuture<Match> byId(String id) {
		TypeReference<Match> type = new TypeReference<Match>() {
		};
		RiotRequest<Match> request = this.createAPIRequest(type, context.region(), BY_ID_URI, id);
		return getRiotObject(request);
	}

}
