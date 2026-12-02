package irelia.service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import org.slf4j.Logger;

import com.fasterxml.jackson.core.type.TypeReference;

import irelia.core.IreliaContext;
import irelia.core.IreliaException;
import irelia.core.IreliaLogger;
import irelia.request.core.RiotDataMapper;
import irelia.request.core.RiotRequest;
import irelia.request.core.RiotRequestBuilder;
import irelia.request.core.RiotRequestType;
import irelia.request.core.RiotResponse;
import irelia.request.exceptions.RiotResponseException;

public class RiotService {

	private static final int NOT_FOUND = 404;
	private static final int TOO_MANY_REQUESTS = 429;
	private static final int MAX_RETRIES = 3;
	private static final String RETRY_AFTER_HEADER = "Retry-After";
	private static final long DEFAULT_RETRY_DELAY_MS = 1000;

	protected final IreliaContext context;
	protected final RiotDataMapper mapper;
	protected final Logger log;

	public RiotService(IreliaContext context) {
		this.context = context;
		this.mapper = new RiotDataMapper();
		this.log = IreliaLogger.SERVICE.logger(getClass());
	}

	public void start() {
		this.log.debug("{} started.", getClass().getSimpleName());
	}

	public String getName() {
		return this.getClass().getSimpleName();
	}

	public void stop() throws IreliaException {

	}

	/** A request builder carrying the key and the timeout of the context. */
	protected <T> RiotRequestBuilder<T> requestBuilder(TypeReference<T> type) {
		return new RiotRequestBuilder<T>(context.key(), type).setTimeout(context.requestTimeout());
	}

	protected <T> RiotRequest<T> createDDragonRequest(TypeReference<T> type, String uri, Object... args) {
		return requestBuilder(type).setRequestType(RiotRequestType.DDRAGON).setURI(uri, args)
				.build();
	}

	protected <T> RiotRequest<T> createRawCommunityRequest(TypeReference<T> type, String uri, Object... args) {
		return this.createRawCommunityRequest(type, uri, "default", args);
	}

	protected <T> RiotRequest<T> createRawCommunityRequest(TypeReference<T> type, String uri, String lang,
			Object... args) {
		return requestBuilder(type).setRequestType(RiotRequestType.RAWCOMMUNITY)
				.setURI(uri, lang, args)
				.build();
	}

	protected <X> CompletableFuture<RiotResponse<X>> sendAsync(RiotRequest<X> request) {
		return this.sendAsync(request, 0);
	}

	private <X> CompletableFuture<RiotResponse<X>> sendAsync(RiotRequest<X> request, int attempt) {
		this.context.dispatcher().submit(request);
		return request.getFuture().thenCompose(response -> {
			if (response.statusCode() == TOO_MANY_REQUESTS && attempt < MAX_RETRIES) {
				long delay = retryAfterMillis(response);
				this.log.warn("Request \"{}\" rate limited (429), retry {}/{} in {} ms", request, attempt + 1,
						MAX_RETRIES, delay);
				Executor delayed = CompletableFuture.delayedExecutor(delay, TimeUnit.MILLISECONDS);
				return CompletableFuture.supplyAsync(() -> this.sendAsync(request.retry(), attempt + 1), delayed)
						.thenCompose(Function.identity());
			}
			if (response.statusCode() / 100 > 2) {
				RiotResponseException error = new RiotResponseException(response);
				if (error.isServerError()) // Riot is failing: visible in the logs even if the caller swallows it
					this.log.warn(error.getMessage());
				throw error;
			}
			return CompletableFuture.completedFuture(response);
		});
	}

	private long retryAfterMillis(RiotResponse<?> response) {
		try {
			return response.headers().firstValue(RETRY_AFTER_HEADER)
					.map(value -> Long.parseLong(value.trim()) * 1000)
					.filter(value -> value >= 0)
					.orElse(DEFAULT_RETRY_DELAY_MS);
		} catch (NumberFormatException e) {
			return DEFAULT_RETRY_DELAY_MS;
		}
	}

	/**
	 * The response mapped to the request type; {@code null} if the resource does not exist (404). Any other
	 * error fails the future ({@link RiotResponseException} for an HTTP error, {@link IreliaException} otherwise).
	 */
	public <X> CompletableFuture<X> getRiotObject(RiotRequest<X> request) {
		return nullIfNotFound(this.sendAsync(request).thenApply(response -> mapper.asRiotDTO(response)));
	}

	/** The raw response body; same error rules as {@link #getRiotObject(RiotRequest)}. */
	public CompletableFuture<byte[]> getData(RiotRequest<byte[]> request) {
		return nullIfNotFound(this.sendAsync(request).thenApply(response -> mapper.asBytes(response)));
	}

	private static <X> CompletableFuture<X> nullIfNotFound(CompletableFuture<X> future) {
		return future.handle((value, ex) -> {
			if (ex == null)
				return value;
			Throwable root = ex instanceof CompletionException && ex.getCause() != null ? ex.getCause() : ex;
			if (root instanceof RiotResponseException riot && riot.getCode() == NOT_FOUND)
				return null;
			throw root instanceof CompletionException completion ? completion : new CompletionException(root);
		});
	}

}
