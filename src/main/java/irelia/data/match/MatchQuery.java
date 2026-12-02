package irelia.data.match;

import irelia.data.community.QueueTypes;
import irelia.request.core.RiotRequestQuery;

public class MatchQuery extends RiotRequestQuery{

    public enum Type {
        ranked, normal, tourney, tutorial;
    }

    private Integer count;
    private Integer start;
    private Long startTime;
    private Long endTime;
    private Long queue;
    private Type type;

    public MatchQuery(Integer count, Integer start, Long startTime, Long endTime, QueueTypes queue, Type type) {
        this.setCount(count);
        this.setStart(start);
        this.setStartTime(startTime);
        this.setEndTime(endTime);
        this.setQueue(queue);
        this.setType(type);
    }

    public MatchQuery() {

    }

    public MatchQuery setCount(Integer count) {
        this.count = count;
        return this;
    }

    public MatchQuery setStart(Integer start) {
        this.start = start;
        return this;
    }

    public MatchQuery setStartTime(Long startTime) {
        this.startTime = startTime;
        return this;
    }

    public MatchQuery setEndTime(Long endTime) {
        this.endTime = endTime;
        return this;
    }

    public MatchQuery setQueue(QueueTypes queue) {
        this.queue = queue == null ? null : queue.getId();
        ;
        return this;
    }

    public MatchQuery setType(Type type) {
        this.type = type;
        return this;
    }

    /** The query parameters, null ones included (skipped by the request builder). */
    public java.util.Map<String, Object> parameters() {
        java.util.Map<String, Object> parameters = new java.util.LinkedHashMap<>();
        parameters.put("count", count);
        parameters.put("start", start);
        parameters.put("startTime", startTime);
        parameters.put("endTime", endTime);
        parameters.put("queue", queue);
        parameters.put("type", type);
        return parameters;
    }

    public String getQueryString(){
        Object[] attr = {count, start, startTime, endTime, queue, type};
        String[] attrName = {"count", "start", "startTime", "endTime", "queue", "type"};
        return super.getQueryString(attrName,attr);
    }

}
