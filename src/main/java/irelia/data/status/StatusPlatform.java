package irelia.data.status;

import java.util.List;

public record StatusPlatform(
        String id,
        String name,
        List<String> locales,
        List<StatusData> maintenances,
        List<StatusData> incidents) {
}
