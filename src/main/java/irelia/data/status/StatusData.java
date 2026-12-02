package irelia.data.status;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StatusData(
        int id,
        @JsonProperty("maintenance_status") String maintenanceStatus,
        @JsonProperty("incident_severity") String incidentSeverity,
        List<StatusContent> titles,
        List<StatusUpdate> updates,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("updated_at") String updatedAt,
        @JsonProperty("archive_at") String archiveAt,
        List<String> platforms) {
}
