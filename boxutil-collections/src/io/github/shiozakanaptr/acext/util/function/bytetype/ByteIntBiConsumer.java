package io.github.shiozakanaptr.acext.util.function.bytetype;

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
public interface ByteIntBiConsumer extends BiConsumer<Byte, Integer> {
    void accept(byte t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(byte, int)
     */
    @Deprecated
    default void accept(Byte t, Integer u) {
        this.accept(t != null ? t : (byte) 0, u != null ? u : (int) 0);
    }
}
