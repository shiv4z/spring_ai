package com.chat.bot.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private Logger getLogger(JoinPoint joinPoint) {
        return LoggerFactory.getLogger(joinPoint.getSignature().getDeclaringTypeName());
    }

    @Pointcut("within(com.chat.bot.rest..*)")
    public void restLayer() {}

    @Pointcut("within(com.chat.bot.service..*)")
    public void serviceLayer() {}

    @Pointcut("within(com.chat.bot.repository..*)")
    public void repositoryLayer() {}

    @Pointcut("within(com.chat.bot.validator..*)")
    public void validatorLayer() {}

    @Pointcut("restLayer() || serviceLayer() || repositoryLayer() || validatorLayer()")
    public void applicationLayers() {}

    @Before("applicationLayers()")
    public void logBefore(JoinPoint joinPoint) {
        Logger logger = getLogger(joinPoint);
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        
        if (logger.isDebugEnabled()) {
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                logger.debug("Entering: {}.{} with arguments: {}", 
                    className, methodName, Arrays.toString(args));
            } else {
                logger.debug("Entering: {}.{}", className, methodName);
            }
        }
    }

    @AfterReturning(pointcut = "applicationLayers()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        Logger logger = getLogger(joinPoint);
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        
        if (logger.isDebugEnabled()) {
            logger.debug("Exiting: {}.{} with result: {}", 
                className, methodName, result);
        }
    }

    @AfterThrowing(pointcut = "applicationLayers()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        Logger logger = getLogger(joinPoint);
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        
        logger.error("Exception in: {}.{} with message: {}", 
            className, methodName, exception.getMessage(), exception);
    }

    @Around("restLayer()")
    public Object logAroundRestLayer(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger logger = getLogger(joinPoint);
        String methodName = joinPoint.getSignature().getName();
        
        long startTime = System.currentTimeMillis();
        
        logger.info("REST API called: {}", methodName);
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            logger.info("REST API completed: {} in {}ms", methodName, executionTime);
            
            return result;
        } catch (Throwable ex) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("REST API failed: {} after {}ms", methodName, executionTime);
            throw ex;
        }
    }

    @Around("serviceLayer()")
    public Object logAroundServiceLayer(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger logger = getLogger(joinPoint);
        String methodName = joinPoint.getSignature().getName();
        
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            if (executionTime > 1000) {
                logger.warn("Service method {} took {}ms (slow)", methodName, executionTime);
            } else {
                logger.debug("Service method {} completed in {}ms", methodName, executionTime);
            }
            
            return result;
        } catch (Throwable ex) {
            logger.error("Service method {} failed: {}", methodName, ex.getMessage());
            throw ex;
        }
    }
}
