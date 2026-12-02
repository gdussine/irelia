package irelia.data.match;

import java.util.List;

public record Team(
        List<Ban> bans,
        Feats feats,
        Objectives objectives,
        int teamId,
        boolean win) {
}
