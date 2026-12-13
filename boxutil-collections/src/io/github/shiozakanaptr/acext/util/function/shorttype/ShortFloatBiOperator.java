package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortFloatBiOperator extends BiFunction<Short, Float, Float> {
    float apply(short t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(short, float)
     */
    @Deprecated
    default Float apply(Short t, Float u) {
        return this.apply(t != null ? t : (short) 0, u != null ? u : (float) 0);
    }
}
