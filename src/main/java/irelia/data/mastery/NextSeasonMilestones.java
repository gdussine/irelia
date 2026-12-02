package irelia.data.mastery;

public record NextSeasonMilestones(
        Object requireGradeCounts,
        int rewardMarks,
        boolean bonus,
        RewardConfig rewardConfig,
        int totalGamesRequires) {
}
