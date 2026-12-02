package irelia.service;

import static irelia.request.dispatch.FakeTransport.limits;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaContext;
import irelia.core.IreliaException;
import irelia.core.Platform;
import irelia.data.league.LeagueQueueType;
import irelia.data.league.LeagueRank;
import irelia.data.league.LeagueTier;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotRequestBuilder;
import irelia.request.core.RiotRequestType;
import irelia.request.dispatch.FakeTransport;
import irelia.request.dispatch.IreliaDispatcher;
import irelia.service.impl.AccountService;
import irelia.service.impl.LeagueService;
import irelia.service.impl.MasteryService;
import irelia.service.impl.MatchService;

/** The URL each service sends: path, query parameters and routing cluster. */
@Tag("UnitTest")
public class RequestRoutingTests {

    private final FakeTransport transport = new FakeTransport();
    private final IreliaDispatcher dispatcher = new IreliaDispatcher(transport);

    @AfterEach
    public void tearDown() {
        dispatcher.stop();
    }

    private IreliaContext context(Platform platform) {
        return new IreliaContext("RGAPI-unit-test", platform, Locale.FRANCE, dispatcher);
    }

    private String sentUri() throws InterruptedException {
        transport.awaitCalls(1, 1000);
        return transport.calls.get(0).request().uri().toString();
    }

    @Test
    public void queryParametersAreNotPartOfTheEndpoint() {
        RiotRequest<String> request = new RiotRequestBuilder<>("RGAPI-unit-test", new TypeReference<String>() {
        }).setRequestType(RiotRequestType.API).setPlatform(Platform.EUW1).setURI("lol/x/%s/top", "a b")
                .addQuery("count", 7).addQuery("skipped", null).addQuery("q", "a&b").build();
        assertEquals("https://euw1.api.riotgames.com/lol/x/a%20b/top?count=7&q=a%26b",
                request.getRequest().uri().toString());
        assertEquals("lol/x/%s/top", request.getEndpoint(), "the method rate limit key ignores the query");
    }

    @Test
    public void masteryTopSendsTheCount() throws Exception {
        new MasteryService(context(Platform.EUW1)).top("p1", 7);
        assertEquals("https://euw1.api.riotgames.com/lol/champion-mastery/v4/champion-masteries/by-puuid/p1/top?count=7",
                sentUri());
    }

    @Test
    public void leagueByQueueSendsThePage() throws Exception {
        new LeagueService(context(Platform.EUW1)).byQueue(LeagueQueueType.RANKED_SOLO_5x5, LeagueTier.GOLD,
                LeagueRank.III, 2);
        assertEquals("https://euw1.api.riotgames.com/lol/league-exp/v4/entries/RANKED_SOLO_5x5/GOLD/III?page=2",
                sentUri());
    }

    @Test
    public void matchQueryIsSentAsParameters() throws Exception {
        new MatchService(context(Platform.EUW1)).byPuuid("p1", 10, 5);
        assertEquals("https://europe.api.riotgames.com/lol/match/v5/matches/by-puuid/p1/ids?count=5&start=10",
                sentUri());
    }

    @Test
    public void seaPlatformsUseSeaForMatchesAndAsiaForAccounts() throws Exception {
        new MatchService(context(Platform.OC1)).byId("OC1_1");
        new AccountService(context(Platform.OC1)).byPuuid("p1");
        transport.awaitCalls(2, 1000);
        assertEquals("sea.api.riotgames.com", transport.calls.get(0).request().uri().getHost());
        assertEquals("asia.api.riotgames.com", transport.calls.get(1).request().uri().getHost());
    }

    @Test
    public void unreadableBodyFailsWithAnIreliaException() throws Exception {
        CompletableFuture<?> account = new AccountService(context(Platform.EUW1)).byPuuid("p1");
        transport.awaitCalls(1, 1000);
        transport.answer(0, 200, limits("20:1", "1:1", "1000:60", "1:60"), "not json");
        ExecutionException e = assertThrows(ExecutionException.class, () -> account.get(1, TimeUnit.SECONDS));
        IreliaException cause = assertInstanceOf(IreliaException.class, e.getCause());
        assertTrue(cause.getMessage().startsWith("Unreadable response of "), cause.getMessage());
    }
}
