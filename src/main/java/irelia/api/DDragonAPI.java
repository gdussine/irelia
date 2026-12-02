package irelia.api;

import java.util.concurrent.CompletableFuture;

import irelia.data.ddragon.Champions;
import irelia.data.ddragon.DDragon;

/** Data Dragon: static game data (champions, profile icons, items) and images. */
public interface DDragonAPI {

    /** The DDragon data of the latest version, loaded once and cached. */
    public CompletableFuture<DDragon> getDDragon();

    /** Forgets the cached DDragon: the next call reloads it (e.g. after a new patch). */
    public void clearCache();

    public CompletableFuture<byte[]> getProfileIcon(Integer iconId);

    public CompletableFuture<byte[]> getChampionIcon(Champions champion);

    public CompletableFuture<byte[]> getChampionSplash(Champions champion, int skinId);

}
