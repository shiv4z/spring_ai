# AOP-Based Logging Implementation

## Overview

The application now uses **Spring AOP (Aspect-Oriented Programming)** for centralized logging instead of manual `@Slf4j` annotations in every class. This provides:

- **Centralized logging logic** - All logging rules in one place
- **Cleaner code** - No logger declarations cluttering classes
- **Consistent logging** - Uniform logging across all layers
- **Performance tracking** - Automatic execution time logging
- **Easy maintenance** - Change logging behavior without touching business logic

## How It Works

### LoggingAspect

The `LoggingAspect` class intercepts method calls across different layers and automatically logs:

1. **Method Entry** - When a method is called with its arguments
2. **Method Exit** - When a method completes with its return value
3. **Exceptions** - When a method throws an exception
4. **Execution Time** - How long methods take to execute

### Pointcuts Defined

```java
@Pointcut("within(com.chat.bot.rest..*)")
public void restLayer() {}

@Pointcut("within(com.chat.bot.service..*)")
public void serviceLayer() {}

@Pointcut("within(com.chat.bot.repository..*)")
public void repositoryLayer() {}

@Pointcut("within(com.chat.bot.validator..*)")
public void validatorLayer() {}
```

## Logging Behavior

### REST Layer
- **INFO level**: API calls and completion with execution time
- **ERROR level**: API failures with execution time
- Automatically logs all REST controller methods

Example output:
```
2024-01-15 10:30:45 - REST API called: uploadDocument
2024-01-15 10:30:47 - REST API completed: uploadDocument in 2000ms
```

### Service Layer
- **DEBUG level**: Method entry/exit with arguments and results
- **WARN level**: Slow methods (> 1 second)
- **ERROR level**: Service failures
- Tracks execution time for performance monitoring

Example output:
```
2024-01-15 10:30:45 - Entering: RagIngestionServiceImpl.ingest with arguments: [file.pdf]
2024-01-15 10:30:47 - Service method ingest completed in 2000ms
```

### Repository Layer
- **DEBUG level**: Database operations
- Automatic logging of all repository method calls

### Validator Layer
- **DEBUG level**: Validation operations
- Logs validation entry and results

### Exception Handling
All exceptions are automatically logged with:
- Class name
- Method name
- Exception message
- Full stack trace

Example output:
```
2024-01-15 10:30:45 - Exception in: RagIngestionServiceImpl.ingest with message: Failed to process document
```

## Configuration

### Enable/Disable Logging Levels

In `application.yml`:

```yaml
logging:
  level:
    com.chat.bot: DEBUG          # All application logs
    com.chat.bot.rest: INFO      # REST layer only
    com.chat.bot.service: DEBUG  # Service layer
    com.chat.bot.aspect: DEBUG   # AOP aspect logs
```

### Performance Threshold

To change the slow method threshold (default: 1000ms), modify `LoggingAspect`:

```java
if (executionTime > 1000) {  // Change this value
    logger.warn("Service method {} took {}ms (slow)", methodName, executionTime);
}
```

## Benefits Over Manual Logging

### Before (Manual Logging)
```java
@Slf4j
@Service
public class MyService {
    public void myMethod(String param) {
        log.info("Entering myMethod with param: {}", param);
        try {
            // business logic
            log.info("Exiting myMethod successfully");
        } catch (Exception ex) {
            log.error("Error in myMethod: {}", ex.getMessage(), ex);
            throw ex;
        }
    }
}
```

### After (AOP Logging)
```java
@Service
public class MyService {
    public void myMethod(String param) {
        // business logic only
    }
}
```

## Customization

### Add Custom Pointcuts

To log additional packages:

```java
@Pointcut("within(com.chat.bot.config..*)")
public void configLayer() {}

@Before("configLayer()")
public void logConfigLayer(JoinPoint joinPoint) {
    // Custom logging logic
}
```

### Exclude Specific Methods

```java
@Pointcut("execution(* com.chat.bot..*.*(..)) && !execution(* com.chat.bot..*.getHealth(..))")
public void excludeHealthCheck() {}
```

### Add Custom Annotations

Create a custom annotation for fine-grained control:

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NoLogging {}

@Pointcut("@annotation(NoLogging)")
public void noLogging() {}

@Around("applicationLayers() && !noLogging()")
public Object logWithExclusion(ProceedingJoinPoint joinPoint) {
    // Logging logic
}
```

## Performance Considerations

- **Minimal overhead**: AOP adds negligible performance impact
- **Conditional logging**: Uses `logger.isDebugEnabled()` checks
- **Async operations**: Logging doesn't block business logic
- **Production-ready**: Safe for production environments

## Monitoring Slow Operations

The aspect automatically warns about slow service methods:

```
2024-01-15 10:30:47 - Service method ingest took 5000ms (slow)
```

This helps identify performance bottlenecks without manual instrumentation.

## Best Practices

1. **Use appropriate log levels**:
   - DEBUG: Detailed information for debugging
   - INFO: Important business events
   - WARN: Potential issues or slow operations
   - ERROR: Failures and exceptions

2. **Avoid logging sensitive data**:
   - The aspect logs method arguments
   - Ensure sensitive data is not passed as plain arguments
   - Use DTOs or sanitize data before logging

3. **Monitor log volume**:
   - DEBUG level can be verbose
   - Use INFO in production
   - Enable DEBUG only for troubleshooting

4. **Leverage execution time tracking**:
   - Identify slow methods
   - Optimize based on metrics
   - Set up alerts for performance degradation

## Troubleshooting

### Logs not appearing?

1. Check log level configuration in `application.yml`
2. Ensure Spring AOP is enabled (auto-configured with starter)
3. Verify pointcut expressions match your package structure

### Too many logs?

1. Increase log level to INFO or WARN
2. Exclude specific packages from logging
3. Use conditional pointcuts

### Need more details?

1. Lower log level to DEBUG
2. Add custom logging in specific methods
3. Use MDC (Mapped Diagnostic Context) for request tracking

## Migration from Manual Logging

All manual `@Slf4j` annotations and logger calls have been removed from:
- ✅ REST Controllers
- ✅ Service Implementations
- ✅ Validators
- ✅ Exception Handlers

The AOP aspect now handles all logging automatically.
