package irelia.data.league;

public record LeagueItem(
        boolean freshBlood,
        boolean inactive,
        boolean veteran,
        boolean hotStreak,
        int wins,
        int losses,
        int leaguePoints,
        MiniSeries miniSeries,
        String puuid,
        LeagueRank rank) {
}
