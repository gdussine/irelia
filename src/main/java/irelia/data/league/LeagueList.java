package irelia.data.league;

import java.util.List;

public record LeagueList(
        List<LeagueItem> entries,
        LeagueTier tier,
        LeagueQueueType queue) {
}
