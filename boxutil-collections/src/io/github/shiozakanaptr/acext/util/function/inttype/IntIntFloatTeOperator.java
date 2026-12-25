package io.github.shiozakanaptr.acext.util.function.inttype;

import io.github.shiozakanaptr.acext.util.function.TeFunction;

/**
 * Type specialization functional interface.
 *
 * @see TeFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntIntFloatTeOperator extends TeFunction<Integer, Integer, Float, Float> {
    float apply(int t, int u, float v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, float)
     */
    @Deprecated
    default Float apply(Integer t, Integer u, Float v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (float) 0);
    }
}
