package dev.masanting.rjaycarl.torrestrace.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marker annotation used to explicitly enable HTTP request tracing.
 * <p>
 * When applied to a controller class or component, this annotation signals
 * the TorresTrace infrastructure to capture and persist request and response
 * details for all incoming HTTP calls within the annotated scope.
 * </p>
 *
 * <p>
 * This annotation is detected at runtime by {@link dev.masanting.rjaycarl.torrestrace.advice.TraceAspect},
 * which marks the current HTTP request as trace-enabled using a request-scoped
 * attribute. Downstream interceptors and tracing components rely on this signal
 * to determine whether tracing should occur.
 * </p>
 *
 * <p>
 * Usage of this annotation provides:
 * <ul>
 *     <li>Fine-grained, opt-in tracing</li>
 *     <li>Explicit control at the class level</li>
 *     <li>Minimal runtime overhead when tracing is disabled</li>
 * </ul>
 * </p>
 *
 * <p><b>Example:</b></p>
 * <pre>
 * {@code
 * @EnableTorresTrace
 * @RestController
 * public class PaymentController {
 *     // traced endpoints
 * }
 * }
 * </pre>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnableTorresTrace {
}
