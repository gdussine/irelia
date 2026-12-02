package irelia.data.summoner;

public record Summoner(
        int profileIconId,
        long revisionDate,
        String puuid,
        long summonerLevel) {
}
