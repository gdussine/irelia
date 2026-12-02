package irelia.core;

import static irelia.request.dispatch.FakeTransport.await;
import static irelia.request.dispatch.FakeTransport.limits;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import irelia.data.account.Account;
import irelia.data.ddragon.DDragon;
import irelia.request.dispatch.FakeTransport;

@Tag("UnitTest")
public class IreliaLifecycleTests {

    private static final String KEY = "RGAPI-unit-test";

    private final FakeTransport transport = new FakeTransport();

    private Irelia.Builder builder() {
        return Irelia.builder(KEY).platform(Platform.EUW1).locale(Locale.FRANCE).transport(transport);
    }

    /** Index of the first call whose URI contains {@code part}, waiting for it. */
    private int callTo(String part) throws InterruptedException {
        await(() -> transport.calls.stream().anyMatch(c -> c.request().uri().toString().contains(part)), 1000);
        for (int i = 0; i < transport.calls.size(); i++)
            if (transport.calls.get(i).request().uri().toString().contains(part))
                return i;
        throw new AssertionError();
    }

    @Test
    public void builderValidatesTheConfiguration() {
        assertThrows(IreliaException.class, () -> Irelia.builder("not-a-key").platform(Platform.EUW1).build());
        assertThrows(NullPointerException.class, () -> Irelia.builder(KEY).build());
        assertThrows(IllegalArgumentException.class,
                () -> Irelia.builder(KEY).platform(Platform.EUW1).requestTimeout(Duration.ZERO).build());
        assertThrows(IreliaException.class, () -> new Irelia("not-a-key", Platform.EUW1, Locale.US));
    }

    @Test
    public void builderSetsTheContext() {
        try (Irelia irelia = builder().requestTimeout(Duration.ofSeconds(3)).build()) {
            assertEquals(Platform.EUW1, irelia.getPlatform());
            assertEquals("fr_FR", irelia.getLang());
            assertEquals(Duration.ofSeconds(3), irelia.getContext().requestTimeout());
            assertFalse(irelia.getContext().toString().contains(KEY), "the key must never be printed");
        }
    }

    @Test
    public void startChecksTheConnection() throws Exception {
        Irelia irelia = builder().build();
        CompletableFuture<Irelia> started = CompletableFuture.supplyAsync(irelia::start);
        transport.answer(callTo("lol/status"), 200, limits("20:1", "1:1", "100:10", "1:10"), "{}");
        assertSame(irelia, started.get(1, TimeUnit.SECONDS));
        assertEquals(Irelia.State.RUNNING, irelia.getState());
        irelia.close();
    }

    @Test
    public void failedConnectionCheckKeepsTheInstanceNew() throws Exception {
        try (Irelia irelia = builder().build()) {
            CompletableFuture<Irelia> started = CompletableFuture.supplyAsync(irelia::start);
            transport.answer(callTo("lol/status"), 401, limits("20:1", "1:1", "100:10", "1:10"));
            ExecutionException e = assertThrows(ExecutionException.class, () -> started.get(1, TimeUnit.SECONDS));
            assertInstanceOf(IreliaException.class, e.getCause());
            assertEquals(Irelia.State.NEW, irelia.getState());
        }
    }

    @Test
    public void stoppedInstanceCannotBeRestarted() {
        Irelia irelia = builder().checkConnectionOnStart(false).build().start();
        assertTrue(irelia.isRunning());
        irelia.stop();
        assertEquals(Irelia.State.STOPPED, irelia.getState());
        assertThrows(IreliaException.class, irelia::start);
        irelia.stop(); // idempotent
        irelia.close();
    }

    @Test
    public void neverStartedInstanceCanBeClosed() {
        Irelia irelia = builder().build();
        irelia.close();
        assertEquals(Irelia.State.STOPPED, irelia.getState());
    }

    @Test
    public void closeFailsPendingRequests() throws Exception {
        CompletableFuture<Account> pending;
        try (Irelia irelia = builder().checkConnectionOnStart(false).build().start()) {
            irelia.account().byPuuid("probe");
            pending = irelia.account().byPuuid("pending"); // waits behind the probe
            callTo("by-puuid/probe");
        }
        ExecutionException e = assertThrows(ExecutionException.class, () -> pending.get(1, TimeUnit.SECONDS));
        assertInstanceOf(IreliaException.class, e.getCause());
    }

    @Test
    public void ddragonIsSharedAndReloadedAfterAFailure() throws Exception {
        try (Irelia irelia = builder().checkConnectionOnStart(false).build().start()) {
            // start() preloads DDragon in background without blocking
            CompletableFuture<DDragon> first = irelia.ddragon().getDDragon();
            assertSame(first, irelia.ddragon().getDDragon(), "concurrent callers share the loading");

            transport.answer(callTo("languages.json"), 500, java.util.Map.of());
            assertThrows(ExecutionException.class, () -> first.get(1, TimeUnit.SECONDS));

            CompletableFuture<DDragon> second = irelia.ddragon().getDDragon();
            assertNotSame(first, second, "a failed loading is not cached");
            await(() -> transport.calls.stream()
                    .filter(c -> c.request().uri().toString().contains("languages.json")).count() == 2, 1000);
        }
    }
}
