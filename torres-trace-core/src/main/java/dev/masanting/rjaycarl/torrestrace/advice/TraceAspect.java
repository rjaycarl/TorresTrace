package dev.masanting.rjaycarl.torrestrace.advice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Aspect responsible for explicitly enabling request tracing at runtime.
 * <p>
 * This aspect intercepts controller classes or methods annotated with
 * {@link dev.masanting.rjaycarl.torrestrace.annotation.EnableTorresTrace}
 * and marks the current {@link jakarta.servlet.http.HttpServletRequest}
 * as trace-enabled by setting a request-scoped attribute.
 * </p>
 *
 * <p>
 * The attribute {@link #TRACE_ENABLED_ATTR} acts as a lightweight
 * signal for downstream components (e.g. interceptors, filters, or
 * persistence layers) to determine whether tracing should be performed
 * for the current request.
 * </p>
 *
 * <p>
 * This design allows trace activation to be:
 * <ul>
 *     <li>Opt-in via annotation</li>
 *     <li>Scoped per HTTP request</li>
 *     <li>Decoupled from servlet filters and interceptors</li>
 * </ul>
 * </p>
 *
 * <p>
 * If no HTTP request context is available (e.g. async execution or
 * non-web invocation), the aspect safely proceeds without modification.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Aspect
@RequiredArgsConstructor
public class TraceAspect {

    /**
     * Request attribute key indicating that tracing is explicitly enabled
     * for the current HTTP request.
     */
    public static final String TRACE_ENABLED_ATTR = "X-TorresTraceENABLED";

    /**
     * Marks the current HTTP request as trace-enabled when the target
     * method or declaring class is annotated with
     * {@link dev.masanting.rjaycarl.torrestrace.annotation.EnableTorresTrace}.
     *
     * <p>
     * The attribute is stored in the request scope and can be consumed
     * by interceptors or other tracing components to conditionally
     * record request/response data.
     * </p>
     *
     * @param joinPoint the intercepted method invocation
     * @return the result of the proceeding join point
     * @throws Throwable if the intercepted method throws an exception
     */
    @Around("@within(dev.masanting.rjaycarl.torrestrace.annotation.EnableTorresTrace) || " +
            "@annotation(dev.masanting.rjaycarl.torrestrace.annotation.EnableTorresTrace)")
    public Object markTraceEnabled(ProceedingJoinPoint joinPoint) throws Throwable {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();

            request.setAttribute(TRACE_ENABLED_ATTR, true);
        }

        return joinPoint.proceed();
    }
}
