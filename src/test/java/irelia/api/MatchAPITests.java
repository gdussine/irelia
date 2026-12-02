package irelia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import irelia.IreliaIntegrationTest;
import irelia.core.Irelia;
import irelia.data.account.Account;
import irelia.data.match.Match;
import irelia.data.match.Participant;

@IreliaIntegrationTest
public class MatchAPITests {

    @Test
    public void lastMatch(Irelia irelia) {
        Account account = irelia.account().byRiotId("Guillaume#TOP").join();
        List<String> ids = irelia.match().byPuuid(account.puuid(), 0, 1).join();
        assertEquals(1, ids.size());

        Match match = irelia.match().byId(ids.get(0)).join();
        assertNotNull(match);
        assertEquals(ids.get(0), match.metadata().matchId());
        assertTrue(match.metadata().participants().contains(account.puuid()));
        assertFalse(match.info().participants().isEmpty());
        Participant me = match.info().participants().stream()
                .filter(p -> p.puuid().equals(account.puuid())).findAny().orElseThrow();
        assertEquals(account.riotId(), me.account().riotId());
        assertNotNull(me.championName());
    }

    @Test
    public void unknownMatchIsNull(Irelia irelia) {
        assertEquals(null, irelia.match().byId("EUW1_1").join());
    }
}
