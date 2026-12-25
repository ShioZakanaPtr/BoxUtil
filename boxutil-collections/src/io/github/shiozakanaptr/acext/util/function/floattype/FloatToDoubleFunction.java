package io.github.shiozakanaptr.acext.util.function.floattype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface FloatToDoubleFunction extends Function<Float, Double> {
    double applyAs(float t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(float)
     */
    @Deprecated
    default Double apply(Float t) {
        return this.applyAs(((Float) t).floatValue());
    }
}
