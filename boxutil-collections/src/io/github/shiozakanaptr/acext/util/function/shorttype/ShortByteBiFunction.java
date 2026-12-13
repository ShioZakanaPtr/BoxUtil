package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortByteBiFunction<R> extends BiFunction<Short, Byte, R> {
    R apply(short t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(short, byte)
     */
    @Deprecated
    default R apply(Short t, Byte u) {
        return this.apply(t != null ? t : (short) 0, u != null ? u : (byte) 0);
    }
}
