package irelia.data.spectator;

import java.util.List;

public record CurrentGameParticipant(
        long championId,
        long profileIconId,
        long teamId,
        long spell1Id,
        long spell2Id,
        long lastSelectedSkinIndex,
        boolean bot,
        String puuid,
        String riotId,
        Perks perks,
        List<GameCustomizationObject> gameCustomizationObjects) {
}
