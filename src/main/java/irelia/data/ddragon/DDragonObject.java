package irelia.data.ddragon;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DDragonObject<T>(
        String type,
        String format,
        String version,
        Map<String, T> data) {
}
