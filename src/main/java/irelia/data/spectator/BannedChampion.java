package irelia.data.spectator;

public record BannedChampion(
        int pickTurn,
        long championId,
        long teamId) {
}
