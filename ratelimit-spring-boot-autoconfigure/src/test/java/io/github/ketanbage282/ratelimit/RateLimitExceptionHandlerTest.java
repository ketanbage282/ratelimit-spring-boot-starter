package io.github.ketanbage282.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitExceptionHandlerTest {

    private final RateLimitExceptionHandler handler = new RateLimitExceptionHandler();

    @Test
    void includesQuotaHeadersWhenLimitIsKnown() {
        var response = handler.handle(new RateLimitExceededException(27, 100));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)).isEqualTo("27");
        assertThat(response.getHeaders().getFirst("X-RateLimit-Limit")).isEqualTo("100");
        assertThat(response.getHeaders().getFirst("X-RateLimit-Remaining")).isEqualTo("0");
        assertThat(response.getBody()).isEqualTo(Map.of(
                "error", "rate_limit_exceeded", "retryAfterSeconds", 27L));
    }

    @Test
    void preservesLegacyExceptionWithoutInventingALimit() {
        var response = handler.handle(new RateLimitExceededException(5));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)).isEqualTo("5");
        assertThat(response.getHeaders()).doesNotContainKey("X-RateLimit-Limit");
        assertThat(response.getHeaders().getFirst("X-RateLimit-Remaining")).isEqualTo("0");
        assertThat(response.getBody()).isEqualTo(Map.of(
                "error", "rate_limit_exceeded", "retryAfterSeconds", 5L));
    }
}
