package irelia.api;

import java.util.concurrent.CompletableFuture;

import irelia.data.status.StatusPlatform;

/** Platform status (lol-status-v4, platform routing). */
public interface StatusAPI {

    /** Maintenances and incidents of the platform. */
    public CompletableFuture<StatusPlatform> platformData();

    /** True if the platform answers, false on any error (never fails). */
    public CompletableFuture<Boolean> isUp();

}
