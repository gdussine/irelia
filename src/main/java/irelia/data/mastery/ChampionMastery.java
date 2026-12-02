package irelia.data.mastery;

import java.util.List;

public record ChampionMastery(
        String puuid,
        long championPointsUntilNextLevel,
        boolean chestGranted,
        long championId,
        long lastPlayTime,
        int championLevel,
        int championPoints,
        long championPointsSinceLastLevel,
        int markRequiredForNextLevel,
        int championSeasonMilestone,
        NextSeasonMilestones nextSeasonMilestone,
        int tokensEarned,
        List<String> milestoneGrades) {
}
