package irelia.request.queue;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.Irelia;
import irelia.core.IreliaException;
import irelia.core.Platform;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotRequestType;
import irelia.request.core.RiotResponse;

@Tag("UnitTest")
public class IreliaQueueTests {

    private static final String FAIL = "fail";
    private static final String HANG = "hang";

    /** Fails requests whose endpoint is FAIL, never answers HANG, answers the others. */
    static class TestQueue extends IreliaQueue {

        TestQueue(Irelia irelia) {
            super(irelia);
        }

        @Override
        public <X> void onRequestSend(RiotRequest<X> request) {
            if (FAIL.equals(request.getEndpoint()))
                throw new IllegalStateException("boom");
            if (!HANG.equals(request.getEndpoint()))
                request.getFuture().complete(new RiotResponse<>(request, null));
        }

        @Override
        public <X> void onResponseReceived(RiotResponse<X> response) {
        }
    }

    private Irelia irelia;
    private TestQueue queue;
    private Thread thread;

    @BeforeEach
    public void setUp() {
        irelia = new Irelia("RGAPI-unit-test", Platform.EUW1, Locale.US);
        queue = new TestQueue(irelia);
        thread = new Thread(queue::run, "TestQueue");
        thread.start();
    }

    @AfterEach
    public void tearDown() throws InterruptedException {
        thread.interrupt();
        thread.join(2000);
        irelia.getQueueManager().stop();
    }

    private static RiotRequest<String> request(String endpoint) {
        HttpRequest http = HttpRequest.newBuilder(URI.create("http://localhost/" + endpoint)).build();
        return new RiotRequest<>(http, RiotRequestType.API, new TypeReference<String>() {
        }, endpoint);
    }

    private static Throwable failureOf(RiotRequest<?> request) {
        ExecutionException e = assertThrows(ExecutionException.class,
                () -> request.getFuture().get(2, TimeUnit.SECONDS));
        return e.getCause();
    }

    @Test
    public void failingRequestDoesNotStopQueue() throws Exception {
        RiotRequest<String> failing = request(FAIL);
        RiotRequest<String> ok = request("ok");
        queue.put(failing);
        queue.put(ok);

        assertInstanceOf(IreliaException.class, failureOf(failing));
        assertNotNull(ok.getFuture().get(2, TimeUnit.SECONDS));
        assertFalse(queue.isStopped());
    }

    @Test
    public void stopFailsInFlightAndPendingRequests() throws Exception {
        RiotRequest<String> inFlight = request(HANG);
        RiotRequest<String> pending = request("ok");
        queue.put(inFlight);
        queue.put(pending);

        thread.interrupt();
        thread.join(2000);

        assertTrue(queue.isStopped());
        assertInstanceOf(IreliaException.class, failureOf(inFlight));
        assertInstanceOf(IreliaException.class, failureOf(pending));
    }

    @Test
    public void putAfterStopFailsImmediately() throws Exception {
        thread.interrupt();
        thread.join(2000);

        RiotRequest<String> late = request("ok");
        queue.put(late);
        assertInstanceOf(IreliaException.class, failureOf(late));
    }
}
