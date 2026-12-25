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
public interface IntIntShortTeOperator extends TeFunction<Integer, Integer, Short, Short> {
    short apply(int t, int u, short v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, short)
     */
    @Deprecated
    default Short apply(Integer t, Integer u, Short v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (short) 0);
    }
}
