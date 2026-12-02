package io.github.ketanbage282.ratelimit;

public class RateLimitExceededException extends RuntimeException {
    private final long retryAfterSeconds;
    private final Integer limit;

    public RateLimitExceededException(long retryAfterSeconds) {
        this(retryAfterSeconds, null);
    }

    public RateLimitExceededException(long retryAfterSeconds, int limit) {
        this(retryAfterSeconds, Integer.valueOf(limit));
    }

    private RateLimitExceededException(long retryAfterSeconds, Integer limit) {
        super("Rate limit exceeded. Retry after " + retryAfterSeconds + "s");
        this.retryAfterSeconds = retryAfterSeconds;
        this.limit = limit;
    }

    public long getRetryAfterSeconds() { return retryAfterSeconds; }

    /** Returns the configured limit, or null when constructed without quota metadata. */
    public Integer getLimit() { return limit; }
}
