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
public interface ByteShortBiConsumer extends BiConsumer<Byte, Short> {
    void accept(byte t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(byte, short)
     */
    @Deprecated
    default void accept(Byte t, Short u) {
        this.accept(t != null ? t : (byte) 0, u != null ? u : (short) 0);
    }
}
