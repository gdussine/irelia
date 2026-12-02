package irelia.request.rate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
public class RiotRequestRatesTests {

    @Test
    public void missingHeadersAreIgnored() {
        RiotRequestRates rates = new RiotRequestRates();
        assertDoesNotThrow(() -> rates.update(null, null));
        assertDoesNotThrow(() -> rates.update("20:1", null));
        assertDoesNotThrow(() -> rates.update(null, "1:1"));
        assertEquals(0, rates.getWaitingTime());
    }

    @Test
    public void missingHeadersKeepPreviousState() {
        RiotRequestRates rates = new RiotRequestRates();
        rates.update("20:1", "20:1");
        long waiting = rates.getWaitingTime();
        assertTrue(waiting > 0);
        rates.update(null, null);
        assertTrue(rates.getWaitingTime() > 0);
    }

    @Test
    public void reachedLimitGivesWaitingTime() {
        RiotRequestRates rates = new RiotRequestRates();
        rates.update("20:1,100:120", "20:1,5:120");
        long waiting = rates.getWaitingTime();
        assertTrue(waiting > 0 && waiting <= 1000, "waiting=" + waiting);
    }

    @Test
    public void notReachedLimitGivesNoWaitingTime() {
        RiotRequestRates rates = new RiotRequestRates();
        rates.update("20:1,100:120", "3:1,5:120");
        assertEquals(0, rates.getWaitingTime());
    }

    @Test
    public void windowCountChangeRebuildsRates() {
        RiotRequestRates rates = new RiotRequestRates();
        rates.update("20:1", "1:1");
        assertDoesNotThrow(() -> rates.update("20:1,100:120", "2:1,2:120"));
        assertEquals(120, rates.getMaxiumTime());
        assertDoesNotThrow(() -> rates.update("20:1", "3:1"));
        assertEquals(1, rates.getMaxiumTime());
    }

    @Test
    public void mismatchedLimitAndCountAreIgnored() {
        RiotRequestRates rates = new RiotRequestRates();
        assertDoesNotThrow(() -> rates.update("20:1,100:120", "20:1"));
        assertEquals(0, rates.getWaitingTime());
    }
}
