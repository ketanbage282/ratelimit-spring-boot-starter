# ratelimit-spring-boot-starter
[![CI](https://github.com/ketanbage282/ratelimit-spring-boot-starter/actions/workflows/ci.yml/badge.svg)](https://github.com/ketanbage282/ratelimit-spring-boot-starter/actions/workflows/ci.yml)
[![](https://jitpack.io/v/ketanbage282/ratelimit-spring-boot-starter.svg)](https://jitpack.io/#ketanbage282/ratelimit-spring-boot-starter)
Annotation-driven rate limiting for Spring Boot. Add the dependency, put `@RateLimit` on a method, and you get 429 responses, Redis-backed limits shared across instances, and Micrometer metrics.

## Why this library?

- **Annotation-first:** one line per endpoint, with SpEL keys such as `#userId`
- **Distributed:** atomic Redis + Lua, so limits hold across many app instances
- **Safe by default:** if Redis goes down, you choose fail-open, fail-closed or in-memory fallback
- **Observable:** `ratelimit.requests` counter tagged by endpoint and result
- **Small:** no custom servers, no heavy dependencies

## Quick start

```xml
<dependency>
  <groupId>io.github.ketanbage282</groupId>
  <artifactId>ratelimit-spring-boot-starter</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

```java
@RateLimit(key = "#userId", limit = 100, window = "1m")
@GetMapping("/orders")
public List<Order> orders(@RequestParam String userId) { ... }
```

When the limit is exceeded, the client gets:

```
HTTP/1.1 429 Too Many Requests
Retry-After: 27
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 0
{"error":"rate_limit_exceeded","retryAfterSeconds":27}
```

`X-RateLimit-Limit` contains the configured annotation limit, and
`X-RateLimit-Remaining` is `0` on blocked responses. Custom code using the
one-argument `RateLimitExceededException` constructor still receives `Retry-After`
and `X-RateLimit-Remaining`; supply the limit with the two-argument constructor
to include `X-RateLimit-Limit` as well.

## Configuration

```yaml
ratelimit:
  enabled: true
  backend: redis            # redis | memory
  key-prefix: "rl:"
  on-failure: fail-open     # fail-open | fail-closed | fallback-to-memory
```

Keep Redis timeouts short so failure handling kicks in quickly:

```yaml
spring.data.redis.connect-timeout: 1s
spring.data.redis.timeout: 1s
```

## Metrics

With Actuator on the classpath: `GET /actuator/metrics/ratelimit.requests`, tagged `endpoint` and `result` (`allowed` or `blocked`).

## How it works

`@RateLimit` → AOP aspect → `RateLimiter` (Redis Lua script, wrapped by a failure-handling decorator, with an in-memory implementation) → allowed, or 429 with `Retry-After`.

## Limitations and roadmap

- [ ] Sliding window algorithm (the fixed window allows bursts at window edges)
- [ ] Eviction of old keys in the in-memory limiter
- [ ] Global servlet filter option
- [ ] Publish to Maven Central

## Contributing

Issues and PRs are welcome. Build with `mvn clean install`. The Redis tests need Docker.

## License

Apache-2.0

## Benchmark

50 concurrent users for 30s, with k6, the demo app and Redis 7 (Docker) all on one machine:
Intel Core i7-8750H (6 cores / 12 threads), 16 GB RAM, Windows 11, JDK 26.

| Endpoint | req/s | avg | p95 | p99 |
|---|---|---|---|---|
| Baseline (no limit) | ~20,200 | 2.19 ms | 5.79 ms | 10.86 ms |
| `@RateLimit` (Redis) | ~10,800 | 4.27 ms | 7.50 ms | 11.97 ms |

The limiter adds roughly 2 ms on average (about 1 ms at p99), which is one Redis round trip per request.
Because the load generator, app and Redis share one machine, treat these as relative numbers, not absolute capacity.

Reproduce: `k6 run -e TARGET=limited bench/load-test.js`

## Try the demo

```bash
docker compose up --build
curl -i "http://localhost:8080/hello?userId=ketan"   # 4th call within 30s returns 429
```

## Installation

Add the JitPack repository:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>
```

Then add the dependency:
### Maven
```xml
<dependency>
    <groupId>io.github.ketanbage282.ratelimit</groupId>
    <artifactId>ratelimit-spring-boot-starter</artifactId>
    <version>0.1.1-SNAPSHOT</version>
</dependency>
```

### Gradle (Groovy)

```groovy
repositories {
maven { url 'https://jitpack.io' }
}

dependencies {
implementation 'io.github.ketanbage282.ratelimit:ratelimit-spring-boot-starter:0.1.1-SNAPSHOT'
}
```
### Gradle (Kotlin DSL)
```kotlin
repositories {
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("io.github.ketanbage282.ratelimit:ratelimit-spring-boot-starter:0.1.1-SNAPSHOT")
}
```

## Limitations and roadmap

- [ ] Sliding window algorithm, because the fixed window allows bursts at window edges (#6)
- [ ] Eviction of old keys in the in-memory limiter (#1)
- [ ] Global servlet filter option (#8)
- [ ] Publish to Maven Central

Want to help? See the [good first issues](https://github.com/ketanbage282/ratelimit-spring-boot-starter/issues?q=is%3Aissue+is%3Aopen+label%3A%22good+first+issue%22) or the [help wanted issues](https://github.com/ketanbage282/ratelimit-spring-boot-starter/issues?q=is%3Aissue+is%3Aopen+label%3A%22help+wanted%22), and read [CONTRIBUTING.md](CONTRIBUTING.md) first.
