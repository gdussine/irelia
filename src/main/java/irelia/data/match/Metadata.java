package irelia.data.match;

import java.util.List;

public record Metadata(
        String dataVersion,
        String matchId,
        List<String> participants) {
}
