package irelia.data.status;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StatusUpdate(
        int id,
        String author,
        boolean publish,
        @JsonProperty("publish_locations") List<String> publishLocations,
        List<StatusContent> translations,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("updated_at") String updatedAt) {
}
