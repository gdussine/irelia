package irelia;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * An integration test against the live Riot API: run by {@code gradle integrationTest} only (tag
 * {@value #TAG}), with a started {@link irelia.core.Irelia} injected by {@link IreliaExtension}.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Tag(IreliaIntegrationTest.TAG)
@ExtendWith(IreliaExtension.class)
public @interface IreliaIntegrationTest {

    String TAG = "APITest";
}
