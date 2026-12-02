package irelia.request.core;

import java.io.IOException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

public class RiotDataMapper {

    /** Shared by every mapper, so each unknown property is logged once per process. */
    static final UnknownPropertyLogger UNKNOWN_PROPERTIES = new UnknownPropertyLogger();

    /**
     * Riot adds fields and enum values without notice: they are ignored (logged once, unknown enum values become
     * {@code null}) instead of failing every request.
     */
    private final ObjectMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
            .addHandler(UNKNOWN_PROPERTIES)
            .build();

    public <T> T asRiotDTO(RiotResponse<T> response) {
        return read(response.body(), response.getRequest().getType());
    }

    public <T> T read(byte[] body, TypeReference<T> type) {
        try {
            return mapper.readValue(body, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] asBytes(RiotResponse<byte[]> response) {
        return response.body();
    }

}
