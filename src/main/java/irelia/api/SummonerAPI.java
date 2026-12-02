package irelia.api;

import java.util.concurrent.CompletableFuture;

import irelia.data.summoner.Summoner;

/** League of Legends summoners (summoner-v4, platform routing). */
public interface SummonerAPI {

    /** The summoner of this account on the platform; {@code null} if it never played there. */
    public CompletableFuture<Summoner> byPuuid(String puuid);

}
