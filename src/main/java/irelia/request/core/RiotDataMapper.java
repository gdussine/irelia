package irelia.request.core;

import java.io.IOException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import irelia.core.IreliaException;

public class RiotDataMapper {

    /** Shared by every mapper, so each unknown property is logged once per process. */
    static final UnknownPropertyLogger UNKNOWN_PROPERTIES = new UnknownPropertyLogger();

    /**
     * Riot adds fields and enum values without notice: they are ignored (logged once, unknown enum values become
     * {@code null}) instead of failing every request.
     */
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
            .addHandler(UNKNOWN_PROPERTIES)
            .build();

    public <T> T asRiotDTO(RiotResponse<T> response) {
        return read(response.body(), response.getRequest().getType(), response.getRequest());
    }

    /** @throws IreliaException if the body cannot be mapped to {@code type} */
    public <T> T read(byte[] body, TypeReference<T> type) {
        return read(body, type, "body");
    }

    private <T> T read(byte[] body, TypeReference<T> type, Object source) {
        try {
            return MAPPER.readValue(body, type);
        } catch (IOException e) {
            throw IreliaException.unreadableResponse(source, type.getType().getTypeName(), e);
        }
    }

    public byte[] asBytes(RiotResponse<byte[]> response) {
        return response.body();
    }

}
