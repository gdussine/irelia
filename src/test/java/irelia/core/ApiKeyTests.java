package irelia.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
public class ApiKeyTests {

    @Test
    public void validation() {
        assertTrue(ApiKey.isValid("RGAPI-0000-1111"));
        assertFalse(ApiKey.isValid(null));
        assertFalse(ApiKey.isValid("RGAPI"));
        assertFalse(ApiKey.isValid("XXXXX-0000-1111"));
        assertEquals("RGAPI-0000-1111", ApiKey.validate("RGAPI-0000-1111"));
        assertThrows(IreliaException.class, () -> ApiKey.validate("bad"));
    }

    @Test
    public void missingSourcesThrowKeyNotFound() {
        assertThrows(IreliaException.class, () -> ApiKey.fromProperties("does-not-exist.properties"));
        assertThrows(IreliaException.class, () -> ApiKey.fromEnv("IRELIA_UNDEFINED_VARIABLE_FOR_TESTS"));
    }
}
