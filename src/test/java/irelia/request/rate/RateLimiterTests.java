package irelia.request.rate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
public class RateLimiterTests {

    private static final long T0 = 1_000_000;
    private static final long WINDOW_1S = 1000 + RateLimiter.MARGIN_MS;

    private RateLimiter limiter() {
        return RateLimiter.application("test");
    }

    @Test
    public void unknownLimitsLetOneProbeThrough() {
        RateLimiter limiter = limiter();
        assertEquals(0, limiter.waitTime(T0));
        limiter.record(T0);
        assertEquals(RateLimiter.PROBE_WAIT_MS, limiter.waitTime(T0));
        limiter.update("20:1", "1:1", T0 + 10);
        assertTrue(limiter.isKnown());
        assertEquals(0, limiter.waitTime(T0 + 10));
    }

    @Test
    public void failedProbeIsReleased() {
        RateLimiter limiter = limiter();
        limiter.record(T0);
        limiter.release();
        assertFalse(limiter.isKnown());
        assertEquals(0, limiter.waitTime(T0));
    }

    @Test
    public void reachedLimitWaitsForTheWindow() {
        RateLimiter limiter = limiter();
        limiter.update("3:1", "1:1", T0);
        limiter.record(T0 + 10);
        limiter.record(T0 + 20);
        // 3 requests in the window (1 counted by Riot + 2 sent since)
        assertEquals(WINDOW_1S, limiter.waitTime(T0));
        assertEquals(WINDOW_1S - 500, limiter.waitTime(T0 + 500));
        assertEquals(0, limiter.waitTime(T0 + WINDOW_1S));
    }

    @Test
    public void slidingWindowReleasesOneSlotAtATime() {
        RateLimiter limiter = limiter();
        limiter.update("2:1", "0:1", T0);
        limiter.record(T0);
        limiter.record(T0 + 300);
        assertEquals(WINDOW_1S, limiter.waitTime(T0));
        // first slot frees at T0 + window, second at T0 + 300 + window
        assertEquals(0, limiter.waitTime(T0 + WINDOW_1S));
        limiter.record(T0 + WINDOW_1S);
        assertEquals(300, limiter.waitTime(T0 + WINDOW_1S));
    }

    @Test
    public void strictestWindowWins() {
        RateLimiter limiter = limiter();
        limiter.update("20:1,3:120", "0:1,0:120", T0);
        limiter.record(T0);
        limiter.record(T0);
        limiter.record(T0);
        assertEquals(120_000 + RateLimiter.MARGIN_MS, limiter.waitTime(T0));
    }

    @Test
    public void higherServerCountIsSynced() {
        RateLimiter limiter = limiter();
        limiter.update("5:1", "5:1", T0); // key used elsewhere: Riot already counts 5
        assertTrue(limiter.waitTime(T0) > 0);
    }

    @Test
    public void countsAreMatchedByDuration() {
        RateLimiter limiter = limiter();
        limiter.update("20:1,3:120", "3:120,1:1", T0);
        assertTrue(limiter.waitTime(T0) > 1000, "the 120s window is full");
    }

    @Test
    public void missingOrMalformedHeadersKeepState() {
        RateLimiter limiter = limiter();
        limiter.update("2:1", "2:1", T0);
        long wait = limiter.waitTime(T0);
        assertDoesNotThrow(() -> limiter.update(null, null, T0));
        assertDoesNotThrow(() -> limiter.update("garbage", "1:1", T0));
        assertDoesNotThrow(() -> limiter.update("", "", T0));
        assertEquals(wait, limiter.waitTime(T0));
    }

    @Test
    public void changedLimitsRebuildWindows() {
        RateLimiter limiter = limiter();
        limiter.update("2:1", "2:1", T0);
        assertTrue(limiter.waitTime(T0) > 0);
        limiter.update("10:1", "2:1", T0);
        assertEquals(0, limiter.waitTime(T0));
    }

    @Test
    public void largeRiotLimitsAreSupported() {
        // Regression: "1200000:600" used to be parsed as 0 requests, which crashed waitTime.
        RateLimiter limiter = RateLimiter.method("test");
        limiter.update("20000:10,1200000:600", "1:10,1:600", T0);
        assertTrue(limiter.isKnown());
        assertEquals(0, limiter.waitTime(T0));
        limiter.record(T0);
        assertEquals(0, limiter.waitTime(T0));
    }

    @Test
    public void zeroLimitIsIgnored() {
        RateLimiter limiter = limiter();
        limiter.update("0:1", "0:1", T0);
        assertFalse(limiter.isKnown());
        assertEquals(0, limiter.waitTime(T0));
    }

    @Test
    public void responseTimeOlderThanLastSendKeepsTheLogSorted() {
        RateLimiter limiter = limiter();
        limiter.update("2:1", "0:1", T0);
        limiter.record(T0 + 500);
        limiter.update("2:1", "2:1", T0 + 100); // response read before the send above
        assertEquals(WINDOW_1S, limiter.waitTime(T0 + 500));
        assertEquals(0, limiter.waitTime(T0 + 500 + WINDOW_1S));
    }

    @Test
    public void blockUntilDelaysEveryRequest() {
        RateLimiter limiter = limiter();
        limiter.update("20:1", "1:1", T0);
        limiter.blockUntil(T0 + 5000);
        assertEquals(5000, limiter.waitTime(T0));
        assertEquals(0, limiter.waitTime(T0 + 5000));
    }
}
