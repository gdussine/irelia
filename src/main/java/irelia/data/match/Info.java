package irelia.data.match;

import java.util.List;

public record Info(
        String endOfGameResult,
        long gameCreation,
        long gameDuration,
        long gameEndTimestamp,
        long gameId,
        String gameMode,
        String gameName,
        long gameStartTimestamp,
        String gameType,
        String gameVersion,
        int mapId,
        List<Participant> participants,
        String platformId,
        int queueId,
        List<Team> teams,
        String tournamentCode) {
}
