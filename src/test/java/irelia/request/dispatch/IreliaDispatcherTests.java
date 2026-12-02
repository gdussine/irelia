package irelia.request.dispatch;

import static irelia.request.dispatch.FakeTransport.await;
import static irelia.request.dispatch.FakeTransport.limits;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaException;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotRequestType;

@Tag("UnitTest")
public class IreliaDispatcherTests {

    private final FakeTransport transport = new FakeTransport();
    private final IreliaDispatcher dispatcher = new IreliaDispatcher(transport);

    @AfterEach
    public void tearDown() {
        dispatcher.stop();
    }

    private static RiotRequest<String> apiRequest(String endpoint) {
        HttpRequest http = HttpRequest.newBuilder(URI.create("https://euw1.api.riotgames.com/" + endpoint)).build();
        return new RiotRequest<>(http, RiotRequestType.API, new TypeReference<String>() {
        }, endpoint);
    }

    private static RiotRequest<String> ddragonRequest() {
        HttpRequest http = HttpRequest.newBuilder(URI.create("https://ddragon.leagueoflegends.com/api/versions.json"))
                .build();
        return new RiotRequest<>(http, RiotRequestType.DDRAGON, new TypeReference<String>() {
        }, "api/versions.json");
    }

    @Test
    public void probeThenRequestsAreSentConcurrently() throws Exception {
        for (int i = 0; i < 10; i++)
            dispatcher.submit(apiRequest("lol/x"));

        // Limits unknown: a single probe request is in flight.
        await(() -> transport.calls.size() == 1, 1000);
        Thread.sleep(200);
        assertEquals(1, transport.calls.size());

        transport.answer(0, 200, limits("20:1,100:120", "1:1,1:120", "50:10", "1:10"));

        // The 9 others leave without waiting for each other's response.
        await(() -> transport.calls.size() == 10, 1000);
    }

    @Test
    public void limitIsRespected() throws Exception {
        dispatcher.submit(apiRequest("lol/x"));
        await(() -> transport.calls.size() == 1, 1000);
        transport.answer(0, 200, limits("2:1", "1:1", "100:10", "1:10"));

        long start = System.currentTimeMillis();
        for (int i = 0; i < 3; i++)
            dispatcher.submit(apiRequest("lol/x"));

        // One slot left in the 1s app window.
        await(() -> transport.calls.size() == 2, 1000);
        Thread.sleep(300);
        assertEquals(2, transport.calls.size());

        await(() -> transport.calls.size() == 4, 3000);
        assertTrue(System.currentTimeMillis() - start >= 900, "the window must have expired");
    }

    @Test
    public void appLimitIsSharedAcrossEndpoints() throws Exception {
        dispatcher.submit(apiRequest("lol/a"));
        await(() -> transport.calls.size() == 1, 1000);
        transport.answer(0, 200, limits("2:1", "1:1", "100:10", "1:10"));

        dispatcher.submit(apiRequest("lol/b")); // probe of method b, last app slot
        dispatcher.submit(apiRequest("lol/a"));
        await(() -> transport.calls.size() == 2, 1000);
        transport.answer(1, 200, limits("2:1", "2:1", "100:10", "1:10"));
        Thread.sleep(300);
        assertEquals(2, transport.calls.size(), "app window full for every endpoint");
        await(() -> transport.calls.size() == 3, 3000);
    }

    @Test
    public void nonApiRequestsAreNotRateLimited() throws Exception {
        for (int i = 0; i < 5; i++)
            dispatcher.submit(ddragonRequest());
        await(() -> transport.calls.size() == 5, 1000);
    }

    @Test
    public void tooManyRequestsBlocksTheApplicationLimiter() throws Exception {
        dispatcher.submit(apiRequest("lol/x"));
        await(() -> transport.calls.size() == 1, 1000);
        Map<String, String> headers = new HashMap<>(limits("100:1", "1:1", "100:10", "1:10"));
        headers.put("Retry-After", "1");
        headers.put("X-Rate-Limit-Type", "application");
        long start = System.currentTimeMillis();
        transport.answer(0, 429, headers);

        dispatcher.submit(apiRequest("lol/other"));
        Thread.sleep(300);
        assertEquals(1, transport.calls.size());
        await(() -> transport.calls.size() == 2, 3000);
        assertTrue(System.currentTimeMillis() - start >= 900);
    }

    @Test
    public void transportFailureCompletesTheFutureAndReleasesTheProbe() throws Exception {
        RiotRequest<String> first = apiRequest("lol/x");
        RiotRequest<String> second = apiRequest("lol/x");
        dispatcher.submit(first);
        dispatcher.submit(second);
        await(() -> transport.calls.size() == 1, 1000);
        transport.calls.get(0).response().completeExceptionally(new java.io.IOException("network down"));

        ExecutionException e = assertThrows(ExecutionException.class, () -> first.getFuture().get(1, TimeUnit.SECONDS));
        assertInstanceOf(IreliaException.class, e.getCause());
        await(() -> transport.calls.size() == 2, 1000);
    }

    @Test
    public void stopFailsPendingAndLateRequests() throws Exception {
        RiotRequest<String> probe = apiRequest("lol/x");
        RiotRequest<String> pending = apiRequest("lol/x");
        dispatcher.submit(probe);
        dispatcher.submit(pending);
        await(() -> transport.calls.size() == 1, 1000);

        dispatcher.stop();
        assertInstanceOf(IreliaException.class,
                assertThrows(ExecutionException.class, () -> pending.getFuture().get(1, TimeUnit.SECONDS)).getCause());

        RiotRequest<String> late = apiRequest("lol/x");
        dispatcher.submit(late);
        assertInstanceOf(IreliaException.class,
                assertThrows(ExecutionException.class, () -> late.getFuture().get(1, TimeUnit.SECONDS)).getCause());
        assertEquals(1, transport.calls.size());
    }
}
