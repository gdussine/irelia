package irelia.api;

import java.util.concurrent.CompletableFuture;

import irelia.data.account.Account;

/** Riot accounts (account-v1, regional routing). Unknown accounts complete with {@code null}. */
public interface AccountAPI {

    /** @throws IllegalArgumentException (immediately) if the gameName or the tagLine is invalid */
    public CompletableFuture<Account> byRiotId(String gameName, String tagLine);

    /**
     * @param riotId {@code "gameName#tagLine"}
     * @throws IllegalArgumentException (immediately) if {@code riotId} is not a valid Riot ID
     */
    public CompletableFuture<Account> byRiotId(String riotId);

    public CompletableFuture<Account> byPuuid(String puuid);
}
