package irelia.data.ddragon;

import java.util.Map;

/**
 * The static data of one DDragon version and language, assembled from several DDragon files (champions,
 * profile icons, items).
 */
public record DDragon(
        String version,
        String lang,
        Map<String, ChampionInfo> champions,
        Map<String, IconInfo> icons,
        Map<String, ItemInfo> items) {

    /** The champion; {@code null} if unknown to this version. */
    public ChampionInfo champion(Champions champion) {
        return champions.get(champion.name());
    }

    /** The profile icon; {@code null} if unknown to this version. */
    public IconInfo icon(int id) {
        return icons.get(Integer.toString(id));
    }

    /** The item; {@code null} if unknown to this version. */
    public ItemInfo item(int id) {
        return items.get(Integer.toString(id));
    }
}
