package irelia.request.rate;

import java.util.ArrayDeque;
import java.util.Iterator;

/**
 * One rate limit window ("limit requests per duration") tracked as a sliding
 * log of send timestamps. A sliding window guarantees that any interval of
 * {@code duration} holds at most {@code limit} requests, so it also respects
 * Riot's fixed windows whatever their alignment. Not thread-safe: guarded by
 * its {@link RateLimiter}.
 */
class RateWindow {

	private final int limit;
	private final long durationMs;
	private final ArrayDeque<Long> log = new ArrayDeque<>();

	RateWindow(int limit, long durationMs) {
		if (limit < 1 || durationMs < 1)
			throw new IllegalArgumentException("Invalid rate window %d/%dms".formatted(limit, durationMs));
		this.limit = limit;
		this.durationMs = durationMs;
	}

	private void purge(long now) {
		while (!log.isEmpty() && log.peekFirst() + durationMs <= now)
			log.pollFirst();
	}

	/** Milliseconds to wait before one more request fits in the window. */
	long waitTime(long now) {
		purge(now);
		if (log.size() < limit)
			return 0;
		// The (size - limit)th oldest request must leave the window first.
		Iterator<Long> it = log.iterator();
		for (int i = 0; i < log.size() - limit; i++)
			it.next();
		return it.next() + durationMs - now;
	}

	void record(long now) {
		append(now);
	}

	// Keeps the log sorted (purge and waitTime rely on it): a response time can be
	// read before a send time recorded by another thread. Moving it later is conservative.
	private void append(long time) {
		Long last = log.peekLast();
		log.addLast(last == null ? time : Math.max(time, last));
	}

	/**
	 * Aligns the local count with the count reported by Riot, which can be higher
	 * when the key is also used elsewhere.
	 */
	void sync(int serverCount, long now) {
		purge(now);
		while (log.size() < serverCount)
			append(now);
	}

	int size(long now) {
		purge(now);
		return log.size();
	}

	int getLimit() {
		return limit;
	}

	long getDurationMs() {
		return durationMs;
	}

	@Override
	public String toString() {
		return "%d/%dms".formatted(limit, durationMs);
	}
}
