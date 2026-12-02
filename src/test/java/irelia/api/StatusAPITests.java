package irelia.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import irelia.IreliaIntegrationTest;
import irelia.core.Irelia;
import irelia.data.status.StatusPlatform;

@IreliaIntegrationTest
public class StatusAPITests {

    @Test
    public void status( Irelia irelia){
        StatusPlatform status = irelia.status().platformData().join();
        assertNotNull(status.id());
        assertNotNull(status.name());
        assertNotNull(status.locales());
        assertNotNull(status.maintenances());
        assertNotNull(status.incidents());
    }

}
