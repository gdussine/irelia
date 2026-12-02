package irelia.request.core;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;

import irelia.core.IreliaLogger;

/**
 * Skips the JSON properties a model does not know, and logs each one once (debug): a hint that Riot added a
 * field and the model may need an update.
 */
public class UnknownPropertyLogger extends DeserializationProblemHandler {

    private final Logger log = IreliaLogger.MAPPER.logger(getClass());
    private final Set<String> reported = ConcurrentHashMap.newKeySet();

    @Override
    public boolean handleUnknownProperty(DeserializationContext context, JsonParser parser,
            JsonDeserializer<?> deserializer, Object beanOrClass, String propertyName) throws IOException {
        Class<?> type = beanOrClass instanceof Class<?> c ? c : beanOrClass.getClass();
        if (reported.add(type.getName() + "." + propertyName))
            log.debug("Unknown property \"{}\" in {}: ignored, the model may need an update.", propertyName,
                    type.getSimpleName());
        parser.skipChildren();
        return true;
    }

    /** The unknown properties met so far, as {@code "fully.qualified.Type.property"}. */
    public Set<String> reported() {
        return Set.copyOf(reported);
    }
}
