package irelia.request.queue;

import java.util.concurrent.TimeUnit;

import irelia.core.Irelia;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotResponse;
import irelia.request.rate.RiotRequestRates;

/**
 * Per-endpoint queue enforcing the method rate limit. It lives until Irelia
 * stops (no idle auto-shutdown, which could lose requests).
 */
public class IreliaMethodQueue extends IreliaQueue {

    private final RiotRequestRates rates;
    private final String endpoint;

    public IreliaMethodQueue(Irelia irelia, String endpoint) {
        super(irelia);
        this.endpoint = endpoint;
        rates = new RiotRequestRates("x-method-rate-limit", "x-method-rate-limit-count");
    }

    @Override
    public <X> void onResponseReceived(RiotResponse<X> response) {
        rates.update(response.headers());
    }

    @Override
    public <X> void onRequestSend(RiotRequest<X> request) {
        irelia.getQueueManager().getScheduler().schedule(() -> {
            irelia.getAppQueue().put(request);
        }, rates.getWaitingTime(), TimeUnit.MILLISECONDS);
    }

    @Override
    public String getName() {
        return super.getName() + "[" + endpoint + "]";
    }

    public String getEndpoint() {
        return endpoint;
    }

}
