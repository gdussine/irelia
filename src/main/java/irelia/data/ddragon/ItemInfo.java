package irelia.data.ddragon;

import java.util.List;
import java.util.Map;

public record ItemInfo(
        String name,
        String description,
        String colloq,
        String plaintext,
        boolean inStore,
        boolean consumed,
        boolean consumeOnFull,
        List<String> into,
        List<String> from,
        ImageInfo image,
        GoldInfo gold,
        List<String> tags,
        int stacks,
        boolean hideFromAll,
        Map<Integer, Boolean> maps,
        Map<String, Integer> stats,
        Map<String, String> effect,
        int depth,
        int specialRecipe,
        String requiredChampion) {
}
