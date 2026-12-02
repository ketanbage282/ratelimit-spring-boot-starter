package io.github.ketanbage282.ratelimit;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RateLimitAspectTest {

    public static class Service {
        @RateLimit(key = "#userId", limit = 2, window = "1m")
        public String call(String userId) {
            return "ok";
        }
    }

    private Service proxy() {
        var factory = new AspectJProxyFactory(new Service());
        factory.addAspect(new RateLimitAspect(new InMemoryRateLimiter(), new KeyResolver()));
        return factory.getProxy();
    }

    @Test
    void blocksAfterLimitPerKey() {
        Service s = proxy();
        assertThat(s.call("u1")).isEqualTo("ok");
        assertThat(s.call("u1")).isEqualTo("ok");
        assertThatThrownBy(() -> s.call("u1"))
                .isInstanceOfSatisfying(RateLimitExceededException.class, ex -> {
                    assertThat(ex.getLimit()).isEqualTo(2);
                    assertThat(ex.getRetryAfterSeconds()).isBetween(1L, 60L);
                    var response = new RateLimitExceptionHandler().handle(ex);
                    assertThat(response.getHeaders().getFirst("X-RateLimit-Limit")).isEqualTo("2");
                    assertThat(response.getHeaders().getFirst("X-RateLimit-Remaining")).isEqualTo("0");
                });
        assertThat(s.call("u2")).isEqualTo("ok");   // different key, own limit
    }

    @Test
    void parsesDurations() {
        assertThat(DurationParser.parse("30s")).isEqualTo(Duration.ofSeconds(30));
        assertThat(DurationParser.parse("5m")).isEqualTo(Duration.ofMinutes(5));
        assertThat(DurationParser.parse("1h")).isEqualTo(Duration.ofHours(1));
    }
}
