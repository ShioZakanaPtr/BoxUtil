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
public interface IntIntDoubleTeFunction<R> extends TeFunction<Integer, Integer, Double, R> {
    R apply(int t, int u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, double)
     */
    @Deprecated
    default R apply(Integer t, Integer u, Double v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (double) 0);
    }
}
