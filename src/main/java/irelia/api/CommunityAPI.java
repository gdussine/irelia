package irelia.api;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import irelia.data.community.QueueInfo;

/** CommunityDragon: game data not exposed by the Riot API. */
public interface CommunityAPI {

    public CompletableFuture<List<QueueInfo>> queue();

}
