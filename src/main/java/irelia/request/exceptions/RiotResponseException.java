package irelia.request.exceptions;

import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.Optional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import irelia.request.core.RiotResponse;

/**
 * An HTTP error answered by Riot (or DDragon / CommunityDragon). The message names the status, the request
 * and, when Riot gives one, its error message: {@code 503 Service unavailable: GET https://... - message}.
 */
public class RiotResponseException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String RETRY_AFTER_HEADER = "Retry-After";
    private static final int TOO_MANY_REQUESTS = 429;

    private final transient RiotResponse<?> response;
    private final int code;
    private final String riotMessage;

    public <T> RiotResponseException(RiotResponse<T> response) {
        this(response, response.statusCode(), riotMessage(response.body()));
    }

    private RiotResponseException(RiotResponse<?> response, int code, String riotMessage) {
        super(message(response, code, riotMessage));
        this.response = response;
        this.code = code;
        this.riotMessage = riotMessage;
    }

    public RiotResponse<?> getResponse() {
        return response;
    }

    /** The HTTP status code, whatever it is. */
    public int getCode() {
        return code;
    }

    /** The known status of this code, if any. */
    public Optional<RiotResponseStatus> getStatus() {
        return Optional.ofNullable(RiotResponseStatus.byCode(code));
    }

    /** The error message of Riot's JSON body ({@code {"status":{"message":...}}}), if any. */
    public Optional<String> getRiotMessage() {
        return Optional.ofNullable(riotMessage);
    }

    /** 4xx: the request itself is wrong (bad parameter, invalid key, forbidden...). */
    public boolean isClientError() {
        return code / 100 == 4;
    }

    /** 5xx: Riot failed (maintenance, overload...), usually temporary. */
    public boolean isServerError() {
        return code / 100 == 5;
    }

    /** True if the same request may succeed later (429 or 5xx): the caller may retry it. */
    public boolean isRetryable() {
        return code == TOO_MANY_REQUESTS || isServerError();
    }

    /** The delay asked by the {@code Retry-After} header (in seconds), if any. */
    public Optional<Duration> getRetryAfter() {
        return response.headers().firstValue(RETRY_AFTER_HEADER).flatMap(value -> {
            try {
                long seconds = Long.parseLong(value.trim());
                return seconds < 0 ? Optional.empty() : Optional.of(Duration.ofSeconds(seconds));
            } catch (NumberFormatException e) {
                return Optional.empty(); // HTTP-date form, not used by Riot
            }
        });
    }

    private static String message(RiotResponse<?> response, int code, String riotMessage) {
        StringBuilder message = new StringBuilder().append(code).append(' ')
                .append(Optional.ofNullable(RiotResponseStatus.byCode(code)).map(RiotResponseStatus::getMessage)
                        .orElse("HTTP error"));
        HttpRequest request = response.getRequest() == null ? null : response.getRequest().getRequest();
        if (request != null) // the key is in a header, never in the URI
            message.append(": ").append(request.method()).append(' ').append(request.uri());
        if (riotMessage != null)
            message.append(" - ").append(riotMessage);
        return message.toString();
    }

    /** Riot's error message, or null for any other body (empty, HTML, XML, malformed...). */
    private static String riotMessage(byte[] body) {
        if (body == null || body.length == 0)
            return null;
        try {
            JsonNode message = JSON.readTree(body).path("status").path("message");
            return message.isTextual() && !message.asText().isBlank() ? message.asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

}
