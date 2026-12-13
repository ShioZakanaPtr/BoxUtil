package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntFloatBiOperator extends BiFunction<Integer, Float, Float> {
    float apply(int t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, float)
     */
    @Deprecated
    default Float apply(Integer t, Float u) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (float) 0);
    }
}
