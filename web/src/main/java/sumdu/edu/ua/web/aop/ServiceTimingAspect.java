package sumdu.edu.ua.web.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceTimingAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceTimingAspect.class);
    private static final long SLOW_MS = 300;

    @Around("execution(* sumdu.edu.ua.core.service..*(..))")
    public Object measure(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            String method = pjp.getSignature().getDeclaringType().getSimpleName() + "." + pjp.getSignature().getName();
            if (ms > SLOW_MS) {
                log.warn("{} is slow: {} ms", method, ms);
            } else {
                log.debug("{} took {} ms", method, ms);
            }
        }
    }
}
