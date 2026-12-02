package irelia.data.community;

import java.util.List;

public record QueueInfo(
        int id,
        String name,
        String shortName,
        String description,
        String detailedDescription,
        String gameSelectModeGroup,
        String gameSelectCategory,
        int gameSelectPriority,
        boolean isSkillTreeQueue,
        boolean isLimitedTimeQueue,
        boolean isBotHonoringAllowed,
        boolean hidePlayerPosition,
        List<Integer> viableChampionRoster,
        String pickMode) {

    @Override
    public String toString() {
        return shortName;
    }
}
