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
public interface FloatFloatBiFunction<R> extends BiFunction<Float, Float, R> {
    R apply(float t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(float, float)
     */
    @Deprecated
    default R apply(Float t, Float u) {
        return this.apply(t != null ? t : (float) 0, u != null ? u : (float) 0);
    }
}
