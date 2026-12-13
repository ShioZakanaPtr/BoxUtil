package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoubleLongBiConsumer extends BiConsumer<Double, Long> {
    void accept(double t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(double, long)
     */
    @Deprecated
    default void accept(Double t, Long u) {
        this.accept(t != null ? t : (double) 0, u != null ? u : (long) 0);
    }
}
