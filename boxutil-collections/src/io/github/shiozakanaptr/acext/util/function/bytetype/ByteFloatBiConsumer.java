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
public interface ByteFloatBiConsumer extends BiConsumer<Byte, Float> {
    void accept(byte t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(byte, float)
     */
    @Deprecated
    default void accept(Byte t, Float u) {
        this.accept(t != null ? t : (byte) 0, u != null ? u : (float) 0);
    }
}
