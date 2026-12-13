package io.github.shiozakanaptr.acext.util.function.bytetype;

import java.util.function.BiFunction;

/**
 * Type specialization functional interface.
 *
 * @see BiFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ByteByteBiFunction<R> extends BiFunction<Byte, Byte, R> {
    R apply(byte t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(byte, byte)
     */
    @Deprecated
    default R apply(Byte t, Byte u) {
        return this.apply(t != null ? t : (byte) 0, u != null ? u : (byte) 0);
    }
}
