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
public interface FloatLongBiFunction<R> extends BiFunction<Float, Long, R> {
    R apply(float t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(float, long)
     */
    @Deprecated
    default R apply(Float t, Long u) {
        return this.apply(t != null ? t : (float) 0, u != null ? u : (long) 0);
    }
}
