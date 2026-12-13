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
public interface LongLongDoubleTeConsumer extends TeConsumer<Long, Long, Double> {
    void accept(long t, long u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(long, long, double)
     */
    @Deprecated
    default void accept(Long t, Long u, Double v) {
        this.accept(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (double) 0);
    }
}
