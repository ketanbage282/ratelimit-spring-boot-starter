package io.github.ketanbage282.ratelimit;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class RateLimitExceptionHandler {

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<Map<String, Object>> handle(RateLimitExceededException ex) {
        var response = ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()))
                .header("X-RateLimit-Remaining", "0");
        if (ex.getLimit() != null) {
            response.header("X-RateLimit-Limit", String.valueOf(ex.getLimit()));
        }
        return response.body(Map.of(
                        "error", "rate_limit_exceeded",
                        "retryAfterSeconds", ex.getRetryAfterSeconds()));
    }
}
