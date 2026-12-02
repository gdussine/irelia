package irelia.api;

import java.util.concurrent.CompletableFuture;

import irelia.data.spectator.CurrentGameInfo;

/** Live games (spectator-v5, platform routing). */
public interface SpectatorAPI {

    /** The game the player is in; {@code null} if not in game. */
    public CompletableFuture<CurrentGameInfo> byPuuid(String puuid);

}
