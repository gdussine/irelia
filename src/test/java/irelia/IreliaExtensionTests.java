package irelia;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Map;
import java.util.concurrent.CompletionException;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.opentest4j.TestAbortedException;

import irelia.request.core.RiotRequest;
import irelia.request.core.RiotRequestType;
import irelia.request.core.RiotResponse;
import irelia.request.dispatch.FakeTransport.FakeResponse;
import irelia.request.exceptions.RiotResponseException;

@Tag("UnitTest")
public class IreliaExtensionTests {

    private final IreliaExtension extension = new IreliaExtension();

    private static CompletionException failure(int status) {
        HttpRequest http = HttpRequest.newBuilder(URI.create("https://euw1.api.riotgames.com/x")).build();
        RiotRequest<String> request = new RiotRequest<>(http, RiotRequestType.API, null, "x");
        return new CompletionException(new RiotResponseException(
                new RiotResponse<>(request, new FakeResponse(http, status, Map.of(), new byte[0]))));
    }

    @Test
    public void riotServerErrorsSkipTheTest() {
        assertThrows(TestAbortedException.class, () -> extension.handleTestExecutionException(null, failure(503)));
    }

    @Test
    public void otherFailuresStillFailTheTest() {
        CompletionException notFound = failure(404);
        assertSame(notFound, assertThrows(CompletionException.class,
                () -> extension.handleTestExecutionException(null, notFound)));
        AssertionError assertion = new AssertionError("wrong value");
        assertSame(assertion, assertThrows(AssertionError.class,
                () -> extension.handleTestExecutionException(null, assertion)));
    }
}
