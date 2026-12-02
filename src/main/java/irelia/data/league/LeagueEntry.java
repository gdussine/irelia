package irelia.data.league;

public record LeagueEntry(
        String puuid,
        LeagueRank rank,
        LeagueTier tier,
        LeagueQueueType queueType,
        int leaguePoints,
        int wins,
        int losses,
        boolean hotStreak,
        boolean veteran,
        boolean freshBlood,
        boolean inactive) {

    /** A single number to compare players: tier, then division, then league points. */
    public int elo() {
        return tier.getEloOffset() + rank.getEloOffset() + leaguePoints;
    }

    @Override
    public String toString() {
        return queueType + ":" + tier + "-" + rank + "-" + leaguePoints + "lp";
    }
}
