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
public interface IntIntLongTeOperator extends TeFunction<Integer, Integer, Long, Long> {
    long apply(int t, int u, long v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, long)
     */
    @Deprecated
    default Long apply(Integer t, Integer u, Long v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (long) 0);
    }
}
