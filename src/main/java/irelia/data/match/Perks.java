package irelia.data.match;

import java.util.List;

public record Perks(
        PerkStats statPerks,
        List<PerkStyle> styles) {
}
