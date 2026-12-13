package io.github.shiozakanaptr.acext.util.function.chartype;

import java.util.function.BiPredicate;

/**
 * Type specialization functional interface.
 *
 * @see BiPredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharByteBiPredicate extends BiPredicate<Character, Byte> {
    boolean test(char t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, byte)
     */
    @Deprecated
    default boolean test(Character t, Byte u) {
        return this.test(t != null ? t : (char) 0, u != null ? u : (byte) 0);
    }
}
