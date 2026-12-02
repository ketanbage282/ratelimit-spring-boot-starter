package io.github.ketanbage282.ratelimit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

@Aspect
public class RateLimitAspect {

    private final RateLimiter limiter;
    private final KeyResolver keyResolver;
    private final RateLimitListener listener; // may be null

    public RateLimitAspect(RateLimiter limiter, KeyResolver keyResolver) {
        this(limiter, keyResolver, null);
    }

    public RateLimitAspect(RateLimiter limiter, KeyResolver keyResolver, RateLimitListener listener) {
        this.limiter = limiter;
        this.keyResolver = keyResolver;
        this.listener = listener;
    }

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint pjp, RateLimit rateLimit) throws Throwable {
        var method = ((MethodSignature) pjp.getSignature()).getMethod();
        String key = keyResolver.resolve(rateLimit.key(), method, pjp.getArgs(), pjp.getTarget());

        RateLimitResult result = limiter.tryAcquire(
                key, rateLimit.limit(), DurationParser.parse(rateLimit.window()));

        if (listener != null) {
            listener.onResult(method.getDeclaringClass().getSimpleName() + "." + method.getName(),
                    result.allowed());
        }
        if (!result.allowed()) {
            throw new RateLimitExceededException(result.retryAfterSeconds(), rateLimit.limit());
        }
        return pjp.proceed();
    }
}
