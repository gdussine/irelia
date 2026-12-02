package irelia.request.queue;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;

import org.slf4j.Logger;

import irelia.core.Irelia;
import irelia.core.IreliaException;
import irelia.core.IreliaLogger;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotResponse;

/**
 * A queue processing one request at a time. A failing request never stops the
 * queue: its failure is carried by the request future. The queue only stops
 * when its thread is interrupted (Irelia stopping) or when {@link #get()}
 * returns {@code null}. When stopped, every pending request is failed.
 */
public abstract class IreliaQueue {

    protected final BlockingQueue<RiotRequest<?>> queue = new LinkedBlockingQueue<>();
    protected final Irelia irelia;
    protected final Logger log = IreliaLogger.LIMITER.logger(getClass());

    private volatile boolean stopped = false;

    public IreliaQueue(Irelia irelia) {
        this.irelia = irelia;
    }

    public abstract <X> void onResponseReceived(RiotResponse<X> response) throws InterruptedException;

    public abstract <X> void onRequestSend(RiotRequest<X> request) throws InterruptedException;

    public void onStopped() {
        this.stopped = true;
        this.failPending();
    }

    public void put(RiotRequest<?> request) {
        try {
            this.queue.put(request);
        } catch (InterruptedException e) {
            request.getFuture().completeExceptionally(IreliaException.stopped(request));
            Thread.currentThread().interrupt();
            return;
        }
        // The queue may have stopped between the check and the put: drain again.
        if (stopped)
            this.failPending();
    }

    public RiotRequest<?> get() throws InterruptedException {
        return queue.take();
    }

    public boolean isStopped() {
        return stopped;
    }

    public void run() {
        log.debug("Queue \"{}\" run", getName());
        try {
            RiotRequest<?> request;
            while ((request = get()) != null) {
                process(request);
            }
            log.debug("Queue \"{}\" auto shutdown", getName());
        } catch (InterruptedException e) {
            log.debug("Queue \"{}\" interrupted. (pending={})", getName(), queue.size());
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            log.error("Queue \"%s\" stopped unexpectedly".formatted(getName()), e);
        } finally {
            onStopped();
        }
    }

    protected <X> void process(RiotRequest<X> request) throws InterruptedException {
        log.debug("Request \"{}\" send", request);
        try {
            onRequestSend(request);
        } catch (InterruptedException e) {
            request.getFuture().completeExceptionally(IreliaException.stopped(request));
            throw e;
        } catch (Exception e) {
            log.warn("Request \"%s\" failed in queue \"%s\"".formatted(request, getName()), e);
            request.getFuture().completeExceptionally(IreliaException.requestFailed(request, e));
            return;
        }

        RiotResponse<X> response;
        try {
            response = request.getFuture().get();
        } catch (InterruptedException e) {
            request.getFuture().completeExceptionally(IreliaException.stopped(request));
            throw e;
        } catch (ExecutionException | CancellationException e) {
            log.debug("Request \"{}\" failed: {}", request, e.getMessage());
            return;
        }

        try {
            onResponseReceived(response);
        } catch (InterruptedException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Response of \"%s\" could not be handled by queue \"%s\"".formatted(request, getName()), e);
        }
    }

    private void failPending() {
        RiotRequest<?> pending;
        while ((pending = queue.poll()) != null) {
            pending.getFuture().completeExceptionally(IreliaException.stopped(pending));
        }
    }

    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public String toString() {
        return "%s[%s]".formatted(getName(), queue.toString());
    }

}
