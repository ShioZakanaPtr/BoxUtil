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
public interface IntIntLongTeConsumer extends TeConsumer<Integer, Integer, Long> {
    void accept(int t, int u, long v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(int, int, long)
     */
    @Deprecated
    default void accept(Integer t, Integer u, Long v) {
        this.accept(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (long) 0);
    }
}
