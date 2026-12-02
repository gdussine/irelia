package irelia.request.queue;

import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import irelia.core.Irelia;
import irelia.core.IreliaException;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotResponse;

public class IreliaHttpQueue extends IreliaQueue {

    public IreliaHttpQueue(Irelia irelia) {
        super(irelia);
    }

    @Override
    public <X> void onResponseReceived(RiotResponse<X> response) {
    }

    @Override
    public <X> void onRequestSend(RiotRequest<X> request) throws InterruptedException {
        try {
            HttpResponse<byte[]> httpResponse = irelia.getHttp().send(request.getRequest(), BodyHandlers.ofByteArray());
            request.getFuture().complete(new RiotResponse<>(request, httpResponse));
        } catch (InterruptedException e) {
            request.getFuture().completeExceptionally(IreliaException.stopped(request));
            throw e;
        } catch (Exception e) {
            // The failure is carried by the request future: the queue itself keeps running.
            request.getFuture().completeExceptionally(IreliaException.requestFailed(request, e));
        }
    }

}
