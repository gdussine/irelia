package irelia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import irelia.IreliaIntegrationTest;
import irelia.core.Irelia;
import irelia.data.account.Account;
import irelia.data.league.LeagueEntry;
import irelia.data.league.LeagueItem;
import irelia.data.league.LeagueList;
import irelia.data.league.LeagueQueueType;
import irelia.data.league.LeagueRank;
import irelia.data.league.LeagueTier;
import irelia.data.summoner.Summoner;

@IreliaIntegrationTest
public class LeagueAPITests {

    @ParameterizedTest
    @ValueSource(strings = { "Soraka en Abaya#Heheh", "Guillaume#EUW", "Guillaume#TOP" })
    public void rankedPlayer( String riotId, Irelia irelia) {
        Account account = irelia.account().byRiotId(riotId).join();
        Summoner summoner = irelia.summoner().byPuuid(account.puuid()).join();
        List<LeagueEntry> leagues = irelia.league().byPuuid(summoner.puuid()).join();
        int counter = 0;
        LeagueEntry teamQ = irelia.league().teamQ(summoner.puuid()).join();
        counter += (teamQ == null ? 0 : 1);
        LeagueEntry soloQ = irelia.league().soloQ(summoner.puuid()).join();
        counter += (soloQ == null ? 0 : 1);
        LeagueEntry flexQ = irelia.league().flexQ(summoner.puuid()).join();
        counter += (flexQ == null ? 0 : 1);
        assertLeagueObject(leagues);
        assertEquals(counter, leagues.size());
    }

    @Test
    public void masterLeague(Irelia irelia) {
        LeagueList masterLeague = irelia.league().masterByQueue(LeagueQueueType.RANKED_SOLO_5x5).join();
        assertLeagueObject(masterLeague);
        assertLeague(LeagueTier.MASTER, LeagueQueueType.RANKED_SOLO_5x5, masterLeague);
    }

    @Test
    public void challengerLeague(Irelia irelia) {
        LeagueList league = irelia.league().challengerByQueue(LeagueQueueType.RANKED_SOLO_5x5).join();
        assertLeagueObject(league);
        assertLeague(LeagueTier.CHALLENGER, LeagueQueueType.RANKED_SOLO_5x5, league);
    }

    @Test
    public void grandMasterLeague(Irelia irelia) {
        LeagueList league = irelia.league().grandmasterByQueue(LeagueQueueType.RANKED_SOLO_5x5).join();
        assertLeagueObject(league);
        assertLeague(LeagueTier.GRANDMASTER, LeagueQueueType.RANKED_SOLO_5x5, league);
    }

    @Test
    public void gold3League(Irelia irelia) {
        List<LeagueEntry> gold3Leagues = irelia.league()
                .byQueue(LeagueQueueType.RANKED_SOLO_5x5, LeagueTier.GOLD, LeagueRank.III, 2).join();
        assertLeagueObject(gold3Leagues);
        for (LeagueEntry gold3League : gold3Leagues) {
            assertLeague(LeagueTier.GOLD, LeagueQueueType.RANKED_SOLO_5x5, gold3League);
        }
        List<LeagueEntry> firstPage = irelia.league()
                .byQueue(LeagueQueueType.RANKED_SOLO_5x5, LeagueTier.GOLD, LeagueRank.III, 1).join();
        assertNotEquals(firstPage.get(0).puuid(), gold3Leagues.get(0).puuid(), "pages 1 and 2 differ");
    }

    private void assertLeague(LeagueTier expectedTier, LeagueQueueType expectedType, LeagueList league) {
        assertEquals(expectedTier, league.tier());
        assertEquals(expectedType, league.queue());
    }

    private void assertLeagueObject(List<LeagueEntry> leagues) {
        for (LeagueEntry league : leagues) {
            assertNotNull(league.rank());
            assertNotNull(league.tier());
            assertNotNull(league.queueType());
            assertNotNull(league.leaguePoints());
            assertNotNull(league.wins());
            assertNotNull(league.losses());
            assertNotNull(league.hotStreak());
            assertNotNull(league.veteran());
            assertNotNull(league.freshBlood());
            assertNotNull(league.freshBlood());
            assertNotNull(league.inactive());
        }
    }

    private void assertLeagueObject(LeagueList leagueList) {
        for (LeagueItem league : leagueList.entries()) {
            assertNotNull(league.rank());
            assertNotNull(leagueList.tier());
            assertNotNull(leagueList.queue());
            assertNotNull(league.leaguePoints());
            assertNotNull(league.wins());
            assertNotNull(league.losses());
            assertNotNull(league.hotStreak());
            assertNotNull(league.veteran());
            assertNotNull(league.freshBlood());
            assertNotNull(league.freshBlood());
            assertNotNull(league.inactive());
        }
    }

    private void assertLeague(LeagueTier expectedTier, LeagueQueueType expectedType, LeagueEntry league) {

        assertEquals(expectedTier, league.tier());
        assertEquals(expectedType, league.queueType());
    }

}
