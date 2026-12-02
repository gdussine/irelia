package irelia.request.dispatch;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

/** Sends an HTTP request asynchronously. Abstracted to test the dispatcher without network. */
@FunctionalInterface
public interface HttpTransport {

	CompletableFuture<HttpResponse<byte[]>> send(HttpRequest request);

}
