package irelia;

import java.util.Locale;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;

import irelia.core.ApiKey;
import irelia.core.Irelia;
import irelia.core.Platform;
import irelia.request.exceptions.RiotResponseException;

/**
 * Starts one {@link Irelia} per test class and injects it. A test failing because Riot itself is failing (5xx,
 * e.g. the frequent 503 on champion rotations) is reported as skipped, not failed: it says nothing about the code.
 */
public class IreliaExtension
        implements BeforeAllCallback, AfterAllCallback, ParameterResolver, TestExecutionExceptionHandler {

    Irelia irelia;

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        this.irelia = Irelia.builder(ApiKey.load()).platform(Platform.EUW1).locale(Locale.FRANCE).build().start();

    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        this.irelia.close();

    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
            throws ParameterResolutionException {
        return parameterContext.getParameter().getType() == Irelia.class;
    }

    @Override
    public @Nullable Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
            throws ParameterResolutionException {
        return irelia;
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            if (cause instanceof RiotResponseException riot)
                Assumptions.assumeFalse(riot.isServerError(), () -> "Riot is failing, test skipped: " + riot.getMessage());
        }
        throw throwable;
    }
}
