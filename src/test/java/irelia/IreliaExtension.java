package irelia;

import java.util.Locale;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

import irelia.core.ApiKey;
import irelia.core.Irelia;
import irelia.core.Platform;

public class IreliaExtension implements BeforeAllCallback, AfterAllCallback, ParameterResolver {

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
}

