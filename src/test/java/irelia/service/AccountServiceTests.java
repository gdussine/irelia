package irelia.service;

import static irelia.request.dispatch.FakeTransport.limits;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import irelia.core.IreliaContext;
import irelia.core.Platform;
import irelia.data.account.Account;
import irelia.request.dispatch.FakeTransport;
import irelia.request.dispatch.IreliaDispatcher;
import irelia.service.impl.AccountService;

/** A service tested alone, without Irelia nor network, thanks to the context injection. */
@Tag("UnitTest")
public class AccountServiceTests {

    private static final String KEY = "RGAPI-unit-test";

    private final FakeTransport transport = new FakeTransport();
    private final IreliaDispatcher dispatcher = new IreliaDispatcher(transport);
    private final AccountService service = new AccountService(
            new IreliaContext(KEY, Platform.EUW1, Locale.FRANCE, dispatcher));

    @AfterEach
    public void tearDown() {
        dispatcher.stop();
    }

    @Test
    public void byRiotIdBuildsTheRequestAndMapsTheResponse() throws Exception {
        CompletableFuture<Account> future = service.byRiotId("Some Name#EUW");

        transport.awaitCalls(1, 1000);
        var request = transport.calls.get(0).request();
        assertEquals("https://europe.api.riotgames.com/riot/account/v1/accounts/by-riot-id/Some%20Name/EUW",
                request.uri().toString());
        assertEquals(KEY, request.headers().firstValue("X-Riot-Token").orElseThrow());

        transport.answer(0, 200, limits("20:1", "1:1", "1000:60", "1:60"),
                "{\"puuid\":\"abc\",\"gameName\":\"Some Name\",\"tagLine\":\"EUW\"}");

        Account account = future.get(1, TimeUnit.SECONDS);
        assertEquals("abc", account.getPuuid());
        assertEquals("Some Name#EUW", account.getRiotId());
    }

    @Test
    public void unknownAccountIsNull() throws Exception {
        CompletableFuture<Account> future = service.byPuuid("unknown");
        transport.awaitCalls(1, 1000);
        transport.answer(0, 404, limits("20:1", "1:1", "1000:60", "1:60"));
        assertNull(future.get(1, TimeUnit.SECONDS));
    }
}
