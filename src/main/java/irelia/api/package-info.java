/**
 * Public API of Irelia: one interface per endpoint group, reached from {@link irelia.api.RiotAPI}.
 *
 * <p>
 * Every method is asynchronous and returns a {@link java.util.concurrent.CompletableFuture}, which:
 * <ul>
 * <li>completes with the requested value on success;</li>
 * <li>completes with {@code null} when the resource does not exist (HTTP 404: unknown account, player not in
 * game, champion never played...);</li>
 * <li>fails with a {@link irelia.request.exceptions.RiotResponseException} on any other HTTP error (429
 * responses are retried before). Its message names the status and the request; {@code getCode()} gives the raw
 * status and {@code isRetryable()} tells a temporary failure (429, 5xx: retry later, e.g. after
 * {@code getRetryAfter()}) from a definitive one (other 4xx);</li>
 * <li>fails with an {@link irelia.core.IreliaException} on a network error, a timeout, or when the
 * {@link irelia.core.Irelia} instance is stopped.</li>
 * </ul>
 * {@code join()} wraps the failure in a {@link java.util.concurrent.CompletionException} and {@code get()} in an
 * {@link java.util.concurrent.ExecutionException}: the exceptions above are their cause.
 */
package irelia.api;
