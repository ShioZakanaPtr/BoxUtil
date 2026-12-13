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
public interface DoubleByteBiConsumer extends BiConsumer<Double, Byte> {
    void accept(double t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(double, byte)
     */
    @Deprecated
    default void accept(Double t, Byte u) {
        this.accept(t != null ? t : (double) 0, u != null ? u : (byte) 0);
    }
}
