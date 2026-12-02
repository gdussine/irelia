package irelia.data.ddragon;

import java.util.List;
import java.util.Map;

public record ChampionInfo(
        String version,
        String id,
        String key,
        String name,
        String title,
        String blurb,
        Map<String, Integer> info,
        ImageInfo image,
        List<String> tags,
        String partype,
        Map<String, Double> stats) {
}
