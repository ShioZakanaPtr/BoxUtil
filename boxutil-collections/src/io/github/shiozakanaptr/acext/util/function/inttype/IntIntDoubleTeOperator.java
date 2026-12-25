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
public interface IntIntDoubleTeOperator extends TeFunction<Integer, Integer, Double, Double> {
    double apply(int t, int u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, double)
     */
    @Deprecated
    default Double apply(Integer t, Integer u, Double v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (double) 0);
    }
}
