package irelia.data;

import static irelia.request.dispatch.FakeTransport.limits;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import irelia.core.IreliaContext;
import irelia.core.Platform;
import irelia.data.account.RiotId;
import irelia.data.community.QueueInfo;
import irelia.data.league.LeagueEntry;
import irelia.data.league.LeagueQueueType;
import irelia.data.league.LeagueRank;
import irelia.data.league.LeagueTier;
import irelia.data.match.Match;
import irelia.data.match.Participant;
import irelia.request.dispatch.FakeTransport;
import irelia.request.dispatch.IreliaDispatcher;
import irelia.service.impl.CommunityService;
import irelia.service.impl.LeagueService;
import irelia.service.impl.MatchService;

/** JSON mapping of the model records: renamed properties, unknown fields and enum values. */
@Tag("UnitTest")
public class ModelMappingTests {

    private static final Map<String, String> LIMITS = limits("20:1", "1:1", "1000:60", "1:60");

    private final FakeTransport transport = new FakeTransport();
    private final IreliaDispatcher dispatcher = new IreliaDispatcher(transport);
    private final IreliaContext context = new IreliaContext("RGAPI-unit-test", Platform.EUW1, Locale.FRANCE,
            dispatcher);

    @AfterEach
    public void tearDown() {
        dispatcher.stop();
    }

    private <T> T answer(CompletableFuture<T> future, String body) throws Exception {
        transport.awaitCalls(1, 1000);
        transport.answer(0, 200, LIMITS, body);
        return future.get(1, TimeUnit.SECONDS);
    }

    @Test
    public void participantMapsRenamedAndUnknownProperties() throws Exception {
        Match match = answer(new MatchService(context).byId("EUW1_1"), """
                {"metadata":{"matchId":"EUW1_1","participants":["p1"]},
                 "info":{"gameId":1,"participants":[{
                    "puuid":"p1","riotIdGameName":"Name","riotIdTagline":"EUW","PlayerScore0":42,
                    "aFieldAddedByRiot":7,
                    "challenges":{"12AssistStreakCount":3,"getTakedownsInAllLanesEarlyJungleAsLaner":2,
                                  "InfernalScalePickup":1,"aChallengeAddedByRiot":5}}]}}
                """);
        assertEquals("EUW1_1", match.metadata().matchId());
        Participant participant = match.info().participants().get(0);
        assertEquals(42, participant.playerScore0());
        assertEquals("Name#EUW", participant.account().riotId());
        assertEquals(7, participant.unknownProperties().get("aFieldAddedByRiot"));
        assertEquals(3, participant.challenges().assist12StreakCount());
        assertEquals(2, participant.challenges().takedownsInAllLanesEarlyJungleAsLaner());
        assertEquals(1, participant.challenges().infernalScalePickup());
        assertEquals(5, participant.challenges().unknownProperties().get("aChallengeAddedByRiot"));
    }

    @Test
    public void leagueEntryIgnoresUnknownFieldsAndEnumValues() throws Exception {
        List<LeagueEntry> entries = answer(new LeagueService(context).byPuuid("p1"), """
                [{"leagueId":"x","puuid":"p1","queueType":"RANKED_SOLO_5x5","tier":"GOLD","rank":"II",
                  "leaguePoints":50,"wins":10,"losses":8,"hotStreak":true},
                 {"puuid":"p1","queueType":"A_QUEUE_ADDED_BY_RIOT","tier":"GOLD","rank":"I"}]
                """);
        LeagueEntry solo = entries.get(0);
        assertEquals(LeagueQueueType.RANKED_SOLO_5x5, solo.queueType());
        assertEquals(LeagueTier.GOLD.getEloOffset() + LeagueRank.II.getEloOffset() + 50, solo.elo());
        assertTrue(solo.hotStreak());
        assertNull(entries.get(1).queueType());
    }

    @Test
    public void booleanPropertiesNamedIsAreMapped() throws Exception {
        List<QueueInfo> queues = answer(new CommunityService(context).queue(), """
                [{"id":420,"shortName":"Solo/Duo","isSkillTreeQueue":true,"hidePlayerPosition":true}]
                """);
        assertEquals(420, queues.get(0).id());
        assertTrue(queues.get(0).isSkillTreeQueue());
        assertTrue(queues.get(0).hidePlayerPosition());
        assertEquals("Solo/Duo", queues.get(0).toString());
    }

    @Test
    public void riotIdIsValidated() {
        assertEquals(new RiotId("Some Name", "EUW"), RiotId.parse("Some Name#EUW"));
        assertEquals("Some Name#EUW", RiotId.parse("Some Name#EUW").toString());
        for (String invalid : List.of("NoTag", "#TAG", "Name#", "Na#EUW", "Name#A#B", "Name#TOOLONG",
                "TheGameNameIsWayTooLong#EUW"))
            assertThrows(IllegalArgumentException.class, () -> RiotId.parse(invalid), invalid);
    }
}
