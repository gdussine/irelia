package irelia;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.RecordComponent;

public class IreliaTestUtils {

    /** Asserts that every component of the model record is non-null. */
    public static void modelIsFull(Record model) throws Exception {
        for (RecordComponent component : model.getClass().getRecordComponents())
            assertNotNull(component.getAccessor().invoke(model), component.getName());
    }

}
