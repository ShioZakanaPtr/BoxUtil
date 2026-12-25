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
public interface IntIntObjTeFunction<V, R> extends TeFunction<Integer, Integer, V, R> {
    R apply(int t, int u, V v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, V)
     */
    @Deprecated
    default R apply(Integer t, Integer u, V v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v);
    }
}
