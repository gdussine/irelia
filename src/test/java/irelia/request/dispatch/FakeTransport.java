package irelia.request.dispatch;

import java.net.URI;
import java.net.http.HttpClient.Version;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

import javax.net.ssl.SSLSession;

/** Test transport: records the sent requests, the test answers them by hand. */
public class FakeTransport implements HttpTransport {

    public record Call(HttpRequest request, CompletableFuture<HttpResponse<byte[]>> response) {
    }

    public final List<Call> calls = new CopyOnWriteArrayList<>();

    @Override
    public CompletableFuture<HttpResponse<byte[]>> send(HttpRequest request) {
        CompletableFuture<HttpResponse<byte[]>> response = new CompletableFuture<>();
        calls.add(new Call(request, response));
        return response;
    }

    public void answer(int index, int status, Map<String, String> headers) {
        answer(index, status, headers, "");
    }

    public void answer(int index, int status, Map<String, String> headers, String body) {
        Call call = calls.get(index);
        call.response().complete(new FakeResponse(call.request(), status, headers,
                body.getBytes(StandardCharsets.UTF_8)));
    }

    /** Waits until {@code count} requests were sent. */
    public void awaitCalls(int count, long timeoutMs) throws InterruptedException {
        await(() -> calls.size() >= count, timeoutMs);
    }

    public static void await(BooleanSupplier condition, long timeoutMs) throws InterruptedException {
        long end = System.currentTimeMillis() + timeoutMs;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > end)
                throw new AssertionError("condition not met in " + timeoutMs + " ms");
            Thread.sleep(10);
        }
    }

    public static Map<String, String> limits(String app, String appCount, String method, String methodCount) {
        return Map.of("x-app-rate-limit", app, "x-app-rate-limit-count", appCount,
                "x-method-rate-limit", method, "x-method-rate-limit-count", methodCount);
    }

    public record FakeResponse(HttpRequest request, int statusCode, Map<String, String> rawHeaders, byte[] body)
            implements HttpResponse<byte[]> {
        @Override
        public HttpHeaders headers() {
            Map<String, List<String>> map = new HashMap<>();
            rawHeaders.forEach((k, v) -> map.put(k, List.of(v)));
            return HttpHeaders.of(map, (a, b) -> true);
        }

        @Override
        public Optional<HttpResponse<byte[]>> previousResponse() {
            return Optional.empty();
        }

        @Override
        public Optional<SSLSession> sslSession() {
            return Optional.empty();
        }

        @Override
        public URI uri() {
            return request.uri();
        }

        @Override
        public Version version() {
            return Version.HTTP_2;
        }
    }
}
