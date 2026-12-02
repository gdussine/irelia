package irelia.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import irelia.data.league.LeagueEntry;
import irelia.data.league.LeagueList;
import irelia.data.league.LeagueQueueType;
import irelia.data.league.LeagueRank;
import irelia.data.league.LeagueTier;

/** Ranked leagues (league-v4, platform routing). */
public interface LeagueAPI {

    /** Every ranked entry of the player; an empty list if unranked. */
    public CompletableFuture<List<LeagueEntry>> byPuuid(String puuid);

    /** The solo/duo entry; {@code null} if unranked in this queue. */
    public CompletableFuture<LeagueEntry> soloQ(String puuid);

    /** The flex entry; {@code null} if unranked in this queue. */
    public CompletableFuture<LeagueEntry> flexQ(String puuid);

    /** The premade 5v5 entry; {@code null} if unranked in this queue. */
    public CompletableFuture<LeagueEntry> teamQ(String puuid);

    public CompletableFuture<LeagueList> challengerByQueue(LeagueQueueType queueType);

    public CompletableFuture<LeagueList> grandmasterByQueue(LeagueQueueType queueType);

    public CompletableFuture<LeagueList> masterByQueue(LeagueQueueType queueType);

    public CompletableFuture<LeagueList> byLeagueId(String leagueId);

    /** One page (starting at 1) of the entries of a tier and division; an empty list past the last page. */
    public CompletableFuture<List<LeagueEntry>> byQueue(LeagueQueueType queueType, LeagueTier tier, LeagueRank division,
            int page);

}
