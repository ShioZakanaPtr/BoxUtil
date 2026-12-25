package io.github.shiozakanaptr.acext.util.function.inttype;

import io.github.shiozakanaptr.acext.util.function.TeConsumer;

/**
 * Type specialization functional interface.
 *
 * @see TeConsumer
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntIntIntTeConsumer extends TeConsumer<Integer, Integer, Integer> {
    void accept(int t, int u, int v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(int, int, int)
     */
    @Deprecated
    default void accept(Integer t, Integer u, Integer v) {
        this.accept(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (int) 0);
    }
}
