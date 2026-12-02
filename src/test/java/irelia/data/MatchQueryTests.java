package irelia.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import irelia.data.community.QueueTypes;
import irelia.data.match.MatchQuery;

@Tag("UnitTest")
public class MatchQueryTests {

    @Test
    public void withersBuildNewQueries() {
        MatchQuery empty = new MatchQuery();
        MatchQuery query = empty.withQueue(QueueTypes.QUEUE_RANKED_SOLODUO_420).withCount(50)
                .withType(MatchQuery.Type.ranked).withPeriod(10, 20);
        assertNull(empty.count(), "a query is immutable");
        Map<String, Object> parameters = query.parameters();
        assertEquals(50, parameters.get("count"));
        assertEquals(420L, parameters.get("queue"));
        assertEquals(MatchQuery.Type.ranked, parameters.get("type"));
        assertEquals(10L, parameters.get("startTime"));
        assertEquals(20L, parameters.get("endTime"));
        assertNull(parameters.get("start"));
    }

    @Test
    public void invalidValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new MatchQuery().withCount(101));
        assertThrows(IllegalArgumentException.class, () -> new MatchQuery().withCount(-1));
        assertThrows(IllegalArgumentException.class, () -> new MatchQuery().withStart(-1));
    }
}
