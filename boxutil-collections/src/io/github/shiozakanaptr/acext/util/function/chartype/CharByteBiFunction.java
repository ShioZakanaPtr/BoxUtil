package io.github.shiozakanaptr.acext.util.function.chartype;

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
public interface CharByteBiFunction<R> extends BiFunction<Character, Byte, R> {
    R apply(char t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(char, byte)
     */
    @Deprecated
    default R apply(Character t, Byte u) {
        return this.apply(t != null ? t : (char) 0, u != null ? u : (byte) 0);
    }
}
