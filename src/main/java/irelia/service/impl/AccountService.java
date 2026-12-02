package irelia.service.impl;

import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.api.AccountAPI;
import irelia.core.IreliaContext;
import irelia.data.account.Account;
import irelia.data.account.RiotId;
import irelia.request.core.RiotRequest;
import irelia.service.RateLimitedRiotService;

public class AccountService extends RateLimitedRiotService implements AccountAPI {

	public AccountService(IreliaContext context) {
		super(context);
	}

	private static final TypeReference<Account> TYPE = new TypeReference<Account>() {
	};

	private final static String BY_RIOT_ID_URI = "riot/account/v1/accounts/by-riot-id/%s/%s";
	private final static String BY_ID = "riot/account/v1/accounts/by-puuid/%s";

	@Override
	public CompletableFuture<Account> byRiotId(RiotId riotId) {
		RiotRequest<Account> request = this.createAPIRequest(TYPE, context.accountRegion(), BY_RIOT_ID_URI,
				riotId.gameName(), riotId.tagLine());
		return getRiotObject(request);
	}

	@Override
	public CompletableFuture<Account> byPuuid(String puuid) {
		RiotRequest<Account> request = this.createAPIRequest(TYPE, context.accountRegion(), BY_ID, puuid);
		return getRiotObject(request);
	}
}
