package com.example.monitoringservice.aspect;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class MonitoringAspect {

    private final MeterRegistry meterRegistry;

    @Around("@within(org.springframework.web.bind.annotation.RestController) || " +
            "@within(org.springframework.stereotype.Controller) || " +
            "@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PatchMapping)")
    public Object monitorApiPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String endpoint = getRequestEndpoint();
        
        if (endpoint == null) {
            return joinPoint.proceed();
        }

        Timer.Sample sample = Timer.start();
        String status = "SUCCESS";
        
        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            status = "ERROR";
            throw e;
        } finally {
            long duration = sample.stop(getTimer(endpoint, className, methodName, status));
            log.debug("API Call - Endpoint: {}, Method: {}.{}, Status: {}, Duration: {}ms", 
                    endpoint, className, methodName, status, duration);
        }
    }

    private Timer getTimer(String endpoint, String className, String methodName, String status) {
        return Timer.builder("http.server.requests")
                .tags(
                        "method", getHttpMethod(),
                        "uri", endpoint,
                        "status", status,
                        "class", className,
                        "handler", methodName
                )
                .description("Timer for API requests")
                .register(meterRegistry);
    }

    private String getRequestEndpoint() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                    .getRequest();
            return request.getRequestURI();
        } catch (Exception e) {
            return null;
        }
    }

    private String getHttpMethod() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                    .getRequest();
            return request.getMethod();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}
