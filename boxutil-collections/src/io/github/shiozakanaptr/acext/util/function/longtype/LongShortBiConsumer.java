package io.github.shiozakanaptr.acext.util.function.longtype;

import java.util.function.BiConsumer;

/**
 * Type specialization functional interface.
 *
 * @see BiConsumer
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongShortBiConsumer extends BiConsumer<Long, Short> {
    void accept(long t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(long, short)
     */
    @Deprecated
    default void accept(Long t, Short u) {
        this.accept(t != null ? t : (long) 0, u != null ? u : (short) 0);
    }
}
