package irelia.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import irelia.core.IreliaContext;
import irelia.core.Platform;
import irelia.data.ddragon.Champions;
import irelia.request.dispatch.FakeTransport;
import irelia.request.dispatch.IreliaDispatcher;
import irelia.request.exceptions.RiotResponseException;
import irelia.service.impl.DDragonService;

/** Error rules of getData, through the DDragon images. */
@Tag("UnitTest")
public class DDragonServiceTests {

    private static final String VERSION = "15.1.1";
    private static final int LOADING_CALLS = 5; // languages, versions, champions, icons, items

    private final FakeTransport transport = new FakeTransport();
    private final IreliaDispatcher dispatcher = new IreliaDispatcher(transport);
    private final DDragonService service = new DDragonService(
            new IreliaContext("RGAPI-unit-test", Platform.EUW1, Locale.FRANCE, dispatcher));

    @AfterEach
    public void tearDown() {
        dispatcher.stop();
    }

    /** Answers the sequential DDragon loading: one known icon (id 1), no champion. */
    private void answerLoading() throws InterruptedException {
        String[] bodies = {
                "[\"en_US\",\"fr_FR\"]",
                "[\"" + VERSION + "\",\"14.24.1\"]",
                "{\"data\":{}}",
                "{\"data\":{\"1\":{\"id\":1,\"image\":{\"full\":\"1.png\"}}}}",
                "{\"data\":{}}" };
        for (int i = 0; i < bodies.length; i++) {
            transport.awaitCalls(i + 1, 1000);
            transport.answer(i, 200, Map.of(), bodies[i]);
        }
    }

    @Test
    public void knownIconIsDownloaded() throws Exception {
        CompletableFuture<byte[]> icon = service.getProfileIcon(1);
        answerLoading();
        transport.awaitCalls(LOADING_CALLS + 1, 1000);
        String uri = transport.calls.get(LOADING_CALLS).request().uri().toString();
        assertTrue(uri.endsWith("cdn/" + VERSION + "/img/profileicon/1.png"), uri);

        transport.answer(LOADING_CALLS, 200, Map.of(), "png");
        assertArrayEquals("png".getBytes(StandardCharsets.UTF_8), icon.get(1, TimeUnit.SECONDS));
    }

    @Test
    public void missingImageIsNull() throws Exception {
        CompletableFuture<byte[]> icon = service.getProfileIcon(1);
        answerLoading();
        transport.awaitCalls(LOADING_CALLS + 1, 1000);
        transport.answer(LOADING_CALLS, 404, Map.of());
        assertNull(icon.get(1, TimeUnit.SECONDS));
    }

    @Test
    public void serverErrorFailsTheFuture() throws Exception {
        CompletableFuture<byte[]> icon = service.getProfileIcon(1);
        answerLoading();
        transport.awaitCalls(LOADING_CALLS + 1, 1000);
        transport.answer(LOADING_CALLS, 500, Map.of());

        ExecutionException e = assertThrows(ExecutionException.class, () -> icon.get(1, TimeUnit.SECONDS));
        RiotResponseException cause = assertInstanceOf(RiotResponseException.class, e.getCause());
        assertEquals(500, cause.getCode());
    }

    @Test
    public void unknownIconOrChampionIsNullWithoutRequest() throws Exception {
        CompletableFuture<byte[]> icon = service.getProfileIcon(999);
        answerLoading();
        assertNull(icon.get(1, TimeUnit.SECONDS));
        assertNull(service.getChampionIcon(Champions.Irelia).get(1, TimeUnit.SECONDS));
        assertNull(service.getChampionSplash(Champions.Irelia, 0).get(1, TimeUnit.SECONDS));
        assertEquals(LOADING_CALLS, transport.calls.size(), "no image is requested");
    }
}
