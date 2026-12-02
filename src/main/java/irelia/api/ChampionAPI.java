package irelia.api;

import java.util.concurrent.CompletableFuture;

import irelia.data.champion.ChampionRotation;

/** Champion rotation (champion-v3, platform routing). */
public interface ChampionAPI {

    /** The free champions of the week. */
    public CompletableFuture<ChampionRotation> rotations();

}
