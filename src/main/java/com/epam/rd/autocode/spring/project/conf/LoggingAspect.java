package com.epam.rd.autocode.spring.project.conf;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    @Pointcut("execution(* com.epam.rd.autocode.spring.project.service.*.*(..))")
    public void serviceLayer() {}

    @Pointcut("execution(* com.epam.rd.autocode.spring.project.controller.*.*(..))")
    public void controllerLayer() {}

    @Around("execution(* com.epam.rd.autocode.spring.project.service..*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        Object[] args = joinPoint.getArgs();
        String argString = args.length > 0 ? Arrays.toString(args) : "METHOD HAS NO ARGUMENTS";

        log.info("RUN SERVICE: SERVICE_METHOD: {}.{}", className, methodName);

        try {
            Object result = joinPoint.proceed();
            log.info("Method {}.{} returned successfully {}", className, methodName, result);
            return result;
        } catch (Exception e) {
            log.error("Exception in {}.{}. Message: {}",
                    className, methodName, e.getMessage());
            throw e;
        }
    }

    @Before("controllerLayer()")
    public void logBeforeController(JoinPoint joinPoint) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        log.info(
                "NEW REQUEST: IP: {}, URL: {}, HTTP_METHOD: {}, CONTROLLER_METHOD: {}.{}",
                request.getRemoteAddr(),
                request.getRequestURL().toString(),
                request.getMethod(),
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName()
        );
    }

    @AfterThrowing(pointcut = "controllerLayer()", throwing = "ex")
    public void logExceptionController(JoinPoint joinPoint, Exception ex) {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();

        log.error("Exception in {}.{}. Exception message: {}", className, methodName, ex.getMessage());
    }
}
