package irelia.data.match;

import java.util.LinkedHashMap;
import java.util.Map;

import irelia.data.community.QueueTypes;

/**
 * Filters of a match history request; {@code null} means "Riot's default". Immutable: build it with the
 * {@code with*} methods, e.g. {@code new MatchQuery().withQueue(QueueTypes.QUEUE_RANKED_SOLODUO_420).withCount(50)}.
 *
 * @param count     number of match ids, 0 to 100 (Riot's default: 20)
 * @param start     number of most recent matches to skip
 * @param startTime epoch timestamp in seconds
 * @param endTime   epoch timestamp in seconds
 */
public record MatchQuery(Integer count, Integer start, Long startTime, Long endTime, QueueTypes queue, Type type) {

    public enum Type {
        ranked, normal, tourney, tutorial;
    }

    /** @throws IllegalArgumentException if {@code count} is not 0-100 or {@code start} is negative */
    public MatchQuery {
        if (count != null && (count < 0 || count > 100))
            throw new IllegalArgumentException("count must be between 0 and 100: " + count);
        if (start != null && start < 0)
            throw new IllegalArgumentException("start must be positive: " + start);
    }

    /** No filter. */
    public MatchQuery() {
        this(null, null, null, null, null, null);
    }

    public MatchQuery withCount(int count) {
        return new MatchQuery(count, start, startTime, endTime, queue, type);
    }

    public MatchQuery withStart(int start) {
        return new MatchQuery(count, start, startTime, endTime, queue, type);
    }

    /** Matches played between two epoch timestamps, in seconds. */
    public MatchQuery withPeriod(long startTime, long endTime) {
        return new MatchQuery(count, start, startTime, endTime, queue, type);
    }

    public MatchQuery withQueue(QueueTypes queue) {
        return new MatchQuery(count, start, startTime, endTime, queue, type);
    }

    public MatchQuery withType(Type type) {
        return new MatchQuery(count, start, startTime, endTime, queue, type);
    }

    /** The query parameters of the request, null ones included (skipped by the request builder). */
    public Map<String, Object> parameters() {
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("count", count);
        parameters.put("start", start);
        parameters.put("startTime", startTime);
        parameters.put("endTime", endTime);
        parameters.put("queue", queue == null ? null : queue.getId());
        parameters.put("type", type);
        return parameters;
    }
}
