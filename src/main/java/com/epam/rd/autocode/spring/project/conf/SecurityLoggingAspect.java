package com.epam.rd.autocode.spring.project.conf;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
public class SecurityLoggingAspect {

    @Before("execution(* com.epam.rd.autocode.spring.project.service.impl.AuthService.authenticate(..))")
    public void logAuthenticationAttempt(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        String email = args.length > 0 ? args[0].toString() : "unknown";

        log.info("AUTHENTICATION ATTEMPT | User: {}", email);
    }

    @AfterReturning("execution(* com.epam.rd.autocode.spring.project.service.impl.AuthService.authenticate(..))")
    public void logSuccessfulAuthentication(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        String email = args.length > 0 ? args[0].toString() : "unknown";

        log.info("AUTHENTICATION SUCCESS | User: {}", email);
    }

    @AfterThrowing(
            pointcut = "execution(* com.epam.rd.autocode.spring.project.service.impl.AuthService.authenticate(..))",
            throwing = "exception"
    )
    public void logFailedAuthentication(JoinPoint joinPoint, Exception exception) {
        Object[] args = joinPoint.getArgs();
        String email = args.length > 0 ? args[0].toString() : "unknown";

        log.warn("AUTHENTICATION FAILED | User: {} | Reason: {}", email, exception.getMessage());
    }
}
