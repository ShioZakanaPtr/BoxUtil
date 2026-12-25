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
public interface IntIntFloatTeConsumer extends TeConsumer<Integer, Integer, Float> {
    void accept(int t, int u, float v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(int, int, float)
     */
    @Deprecated
    default void accept(Integer t, Integer u, Float v) {
        this.accept(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (float) 0);
    }
}
