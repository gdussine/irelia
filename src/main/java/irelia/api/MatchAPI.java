package irelia.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import irelia.data.match.Match;
import irelia.data.match.MatchQuery;

/** Match history (match-v5, regional routing). */
public interface MatchAPI {

    /** The ids of the matches of the player matching the query, most recent first. */
    public CompletableFuture<List<String>> byPuuid(String puuid, MatchQuery query);

    /** The ids of the last 20 matches of the player, most recent first. */
    public default CompletableFuture<List<String>> byPuuid(String puuid) {
        return byPuuid(puuid, new MatchQuery());
    }

    /** The ids of the matches played between two epoch timestamps, in seconds. */
    public default CompletableFuture<List<String>> byPuuid(String puuid, long startTime, long endTime) {
        return byPuuid(puuid, new MatchQuery().withPeriod(startTime, endTime));
    }

    /**
     * {@code count} match ids (at most 100), skipping the {@code start} most recent ones.
     *
     * @throws IllegalArgumentException (immediately) if {@code count} is not 0-100 or {@code start} is negative
     */
    public default CompletableFuture<List<String>> byPuuid(String puuid, int start, int count) {
        return byPuuid(puuid, new MatchQuery().withStart(start).withCount(count));
    }

    /** A match by its id (e.g. {@code "EUW1_1234567890"}); {@code null} if unknown. */
    public CompletableFuture<Match> byId(String id);

}
