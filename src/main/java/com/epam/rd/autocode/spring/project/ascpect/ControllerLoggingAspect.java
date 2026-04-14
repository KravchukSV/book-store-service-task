package com.epam.rd.autocode.spring.project.ascpect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class ControllerLoggingAspect {

    @Pointcut("@within(org.springframework.stereotype.Controller)")
    public void allControllers() {}

    @Around("allControllers()")
    public Object logControllerAccess(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "Anonymous";

        String methodName = joinPoint.getSignature().toShortString();
        String httpMethod = (request != null) ? request.getMethod() : "N/A";
        String uri = (request != null) ? request.getRequestURI() : "N/A";

        log.info(">> [USER: {}] HTTP {} {} | Method: {} | Args: {}",
                username, httpMethod, uri, methodName, Arrays.toString(joinPoint.getArgs()));

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable throwable) {
            log.error("!! [USER: {}] Exception in {}: {}", username, methodName, throwable.getMessage());
            throw throwable;
        }

        long executionTime = System.currentTimeMillis() - start;
        log.info("<< [USER: {}] Method {} finished in {}ms", username, methodName, executionTime);

        return result;
    }
}
