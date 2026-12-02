package irelia.api;

import java.util.concurrent.CompletableFuture;

import irelia.data.account.Account;
import irelia.data.account.RiotId;

/** Riot accounts (account-v1, regional routing). Unknown accounts complete with {@code null}. */
public interface AccountAPI {

    public CompletableFuture<Account> byRiotId(RiotId riotId);

    /** @throws IllegalArgumentException (immediately) if the gameName or the tagLine is invalid */
    public default CompletableFuture<Account> byRiotId(String gameName, String tagLine) {
        return byRiotId(new RiotId(gameName, tagLine));
    }

    /**
     * @param riotId {@code "gameName#tagLine"}
     * @throws IllegalArgumentException (immediately) if {@code riotId} is not a valid Riot ID
     */
    public default CompletableFuture<Account> byRiotId(String riotId) {
        return byRiotId(RiotId.parse(riotId));
    }

    public CompletableFuture<Account> byPuuid(String puuid);
}
