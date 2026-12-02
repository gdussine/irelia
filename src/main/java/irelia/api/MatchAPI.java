package irelia.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import irelia.data.match.Match;
import irelia.data.match.MatchQuery;

/** Match history (match-v5, regional routing). */
public interface MatchAPI {

    /** The ids of the last 20 matches of the player, most recent first. */
    public CompletableFuture<List<String>> byPuuid(String puuid);

    /** The ids of the matches played between two epoch timestamps, in seconds. */
    public CompletableFuture<List<String>> byPuuid(String puuid, long startTime, long endTime);

    /** {@code count} match ids (Riot allows at most 100), skipping the {@code start} most recent ones. */
    public CompletableFuture<List<String>> byPuuid(String puuid, int start, int count);

    public CompletableFuture<List<String>> byPuuid(String puuid, MatchQuery query);

    /** A match by its id (e.g. {@code "EUW1_1234567890"}); {@code null} if unknown. */
    public CompletableFuture<Match> byId(String id);

}
