package irelia.service;

import static irelia.request.dispatch.FakeTransport.limits;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import irelia.core.IreliaContext;
import irelia.core.Platform;
import irelia.data.account.Account;
import irelia.request.dispatch.FakeTransport;
import irelia.request.dispatch.IreliaDispatcher;
import irelia.request.exceptions.RiotResponseException;
import irelia.request.exceptions.RiotResponseStatus;
import irelia.service.impl.AccountService;

@Tag("UnitTest")
public class RiotResponseExceptionTests {

    private static final String URI = "https://europe.api.riotgames.com/riot/account/v1/accounts/by-puuid/abc";

    private final FakeTransport transport = new FakeTransport();
    private final IreliaDispatcher dispatcher = new IreliaDispatcher(transport);
    private final AccountService service = new AccountService(
            new IreliaContext("RGAPI-unit-test", Platform.EUW1, Locale.FRANCE, dispatcher));

    @AfterEach
    public void tearDown() {
        dispatcher.stop();
    }

    /** The exception failing a request answered with this status, extra headers and body. */
    private RiotResponseException failWith(int status, Map<String, String> headers, String body) throws Exception {
        CompletableFuture<Account> future = service.byPuuid("abc");
        transport.awaitCalls(1, 1000);
        Map<String, String> all = new HashMap<>(limits("20:1", "1:1", "1000:60", "1:60"));
        all.putAll(headers);
        transport.answer(0, status, all, body);
        ExecutionException e = assertThrows(ExecutionException.class, () -> future.get(1, TimeUnit.SECONDS));
        return assertInstanceOf(RiotResponseException.class, e.getCause());
    }

    @Test
    public void serverErrorNamesTheRequestAndIsRetryable() throws Exception {
        RiotResponseException e = failWith(503, Map.of(), "");
        assertEquals(503, e.getCode());
        assertEquals(Optional.of(RiotResponseStatus.ERR_503), e.getStatus());
        assertEquals("503 Service unavailable: GET " + URI, e.getMessage());
        assertTrue(e.isServerError());
        assertTrue(e.isRetryable());
        assertFalse(e.isClientError());
        assertEquals(Optional.empty(), e.getRetryAfter());
    }

    @Test
    public void unknownCodeIsKept() throws Exception {
        RiotResponseException e = failWith(520, Map.of(), "");
        assertEquals(520, e.getCode());
        assertEquals(Optional.empty(), e.getStatus());
        assertEquals("520 HTTP error: GET " + URI, e.getMessage());
        assertTrue(e.isRetryable());
    }

    @Test
    public void riotMessageIsExtracted() throws Exception {
        RiotResponseException e = failWith(403, Map.of(), "{\"status\":{\"message\":\"Forbidden\",\"status_code\":403}}");
        assertEquals(Optional.of("Forbidden"), e.getRiotMessage());
        assertEquals("403 Forbidden: GET " + URI + " - Forbidden", e.getMessage());
        assertTrue(e.isClientError());
        assertFalse(e.isRetryable());
    }

    @Test
    public void nonRiotBodyIsIgnored() throws Exception {
        RiotResponseException e = failWith(500, Map.of(), "<html><body>Oops</body></html>");
        assertEquals(Optional.empty(), e.getRiotMessage());
        assertEquals("500 Internal server error: GET " + URI, e.getMessage());
    }

    @Test
    public void retryAfterIsRead() throws Exception {
        assertEquals(Optional.of(Duration.ofSeconds(7)), failWith(503, Map.of("Retry-After", "7"), "").getRetryAfter());
    }
}
