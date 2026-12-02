package irelia.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import irelia.data.ddragon.Champions;
import irelia.data.mastery.ChampionMastery;

/** Champion masteries (champion-mastery-v4, platform routing). */
public interface MasteryAPI {

    /** Every mastery of the player, highest points first. */
    public CompletableFuture<List<ChampionMastery>> byPuuid(String puuid);

    /** The mastery of one champion, by its numeric key; {@code null} if never played. */
    public CompletableFuture<ChampionMastery> byChampion(String puuid, long championId);

    /** The mastery of one champion; {@code null} if never played. */
    public CompletableFuture<ChampionMastery> byChampion(String puuid, Champions champion);

    /** The 3 highest masteries. */
    public CompletableFuture<List<ChampionMastery>> top(String puuid);

    /** The {@code count} highest masteries. */
    public CompletableFuture<List<ChampionMastery>> top(String puuid, int count);

    /** The total mastery score (sum of the champion levels). */
    public CompletableFuture<Integer> score(String puuid);

}
