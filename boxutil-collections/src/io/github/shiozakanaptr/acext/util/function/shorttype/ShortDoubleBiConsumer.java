package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortDoubleBiConsumer extends BiConsumer<Short, Double> {
    void accept(short t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(short, double)
     */
    @Deprecated
    default void accept(Short t, Double u) {
        this.accept(t != null ? t : (short) 0, u != null ? u : (double) 0);
    }
}
