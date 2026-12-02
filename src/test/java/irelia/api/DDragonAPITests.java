package irelia.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import irelia.IreliaIntegrationTest;
import irelia.core.Irelia;
import irelia.data.ddragon.ChampionInfo;
import irelia.data.ddragon.Champions;
import irelia.data.ddragon.DDragon;

@IreliaIntegrationTest
public class DDragonAPITests {

    @Test
    public void ddragon(Irelia irelia) {
        DDragon dragon = irelia.ddragon().getDDragon().join();
        assertEquals("fr_FR", dragon.lang());
        assertFalse(dragon.items().isEmpty());
        assertNotNull(dragon.icon(1));
        ChampionInfo info = dragon.champion(Champions.Irelia);
        assertEquals(Long.toString(Champions.Irelia.getKey()), info.key());
        assertNotNull(info.image().full());
    }

    @Test
    public void images(Irelia irelia) {
        assertTrue(irelia.ddragon().getChampionIcon(Champions.Irelia).join().length > 0);
        assertTrue(irelia.ddragon().getProfileIcon(1).join().length > 0);
    }
}
