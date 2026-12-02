package irelia.data.spectator;

import java.util.List;

import irelia.data.community.QueueTypes;

public record CurrentGameInfo(
        long gameId,
        long gameStartTime,
        long mapId,
        long gameLength,
        long gameQueueConfigId,
        String gameType,
        String platformId,
        String gameMode,
        SpectatorObserver observers,
        List<BannedChampion> bannedChampions,
        List<CurrentGameParticipant> participants) {

    public QueueTypes queueType() {
        return QueueTypes.from(gameQueueConfigId);
    }
}
