package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongLongIntTeConsumer extends TeConsumer<Long, Long, Integer> {
    void accept(long t, long u, int v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(long, long, int)
     */
    @Deprecated
    default void accept(Long t, Long u, Integer v) {
        this.accept(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (int) 0);
    }
}
