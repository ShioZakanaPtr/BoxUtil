package io.github.shiozakanaptr.acext.annotation;

import java.lang.annotation.*;

/**
 * An integral value annotated with {@code @NotBinaryZero} must not be
 * {@code 0}, and a floating-point value annotated with {@code @NotBinaryZero}
 * must not be {@code +0.0}.
 *
 * <p>Strictly speaking, the binary representation of an annotated integral or
 * floating-point value must not be all zeros and must contain at least one bit
 * set to 1. For floating-point values, the IEEE 754 specification gives
 * {@code +0.0} and {@code -0.0} distinct binary representations, so only
 * {@code +0.0} is prohibited. {@code -0.0} may still be passed, assigned, or
 * returned.
 *
 * <p>This annotation is intended for documentation purposes only and has no
 * effect at runtime.
 *
 * <pre>{@code
 * @NotBinaryZero int retryCount;
 * @NotBinaryZero long getBirthday();
 * double divide(@NotBinaryZero double divisor);
 * void write(@NotBinaryZero("count must be not zero") long count);
 * }</pre>
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@Documented
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER, ElementType.LOCAL_VARIABLE, ElementType.TYPE_USE})
public @interface NotBinaryZero {
    /**
     * Returns a custom message describing the zero-value constraint for the
     * annotated element.
     *
     * @return the custom message, or an empty string when no message is provided
     */
    String value() default "";

    /**
     * Returns the exception type associated with a violation of the zero-value
     * constraint.
     *
     * @return the exception class, {@link Exception} by default
     */
    Class<? extends Exception> exception() default Exception.class;
}
