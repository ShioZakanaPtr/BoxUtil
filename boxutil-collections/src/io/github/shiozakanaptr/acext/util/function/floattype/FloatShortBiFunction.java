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
public interface FloatShortBiFunction<R> extends BiFunction<Float, Short, R> {
    R apply(float t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(float, short)
     */
    @Deprecated
    default R apply(Float t, Short u) {
        return this.apply(t != null ? t : (float) 0, u != null ? u : (short) 0);
    }
}
