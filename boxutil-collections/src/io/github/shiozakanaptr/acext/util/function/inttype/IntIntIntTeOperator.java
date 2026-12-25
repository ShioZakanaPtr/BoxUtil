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
public interface IntIntIntTeOperator extends TeFunction<Integer, Integer, Integer, Integer> {
    int apply(int t, int u, int v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, int)
     */
    @Deprecated
    default Integer apply(Integer t, Integer u, Integer v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (int) 0);
    }
}
