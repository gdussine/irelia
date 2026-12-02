package irelia.request.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.data.match.Participant;
import irelia.data.summoner.Summoner;

@Tag("UnitTest")
public class UnknownPropertyLoggerTests {

    private final RiotDataMapper mapper = new RiotDataMapper();

    private <T> T read(String json, TypeReference<T> type) {
        return mapper.read(json.getBytes(StandardCharsets.UTF_8), type);
    }

    @Test
    public void unknownPropertiesAreSkippedAndReported() {
        Summoner summoner = read("""
                {"puuid":"p1","summonerLevel":30,"unknownSummonerField":{"nested":[1,2]},"profileIconId":7}
                """, new TypeReference<Summoner>() {
                });
        assertEquals("p1", summoner.puuid());
        assertEquals(7, summoner.profileIconId(), "the properties after the unknown one are still read");
        assertTrue(RiotDataMapper.UNKNOWN_PROPERTIES.reported()
                .contains(Summoner.class.getName() + ".unknownSummonerField"));
    }

    @Test
    public void anySetterModelsKeepTheirUnknownProperties() {
        Participant participant = read("{\"puuid\":\"p1\",\"unknownParticipantField\":1}",
                new TypeReference<Participant>() {
                });
        assertEquals(1, participant.unknownProperties().get("unknownParticipantField"));
        assertFalse(RiotDataMapper.UNKNOWN_PROPERTIES.reported()
                .contains(Participant.class.getName() + ".unknownParticipantField"));
    }
}
