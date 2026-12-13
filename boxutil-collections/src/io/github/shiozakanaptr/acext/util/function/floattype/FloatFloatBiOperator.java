package io.github.shiozakanaptr.acext.util.function.floattype;

import java.util.function.BiFunction;

/**
 * Type specialization functional interface.
 *
 * @see BiFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface FloatFloatBiOperator extends BiFunction<Float, Float, Float> {
    float apply(float t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(float, float)
     */
    @Deprecated
    default Float apply(Float t, Float u) {
        return this.apply(t != null ? t : (float) 0, u != null ? u : (float) 0);
    }
}
