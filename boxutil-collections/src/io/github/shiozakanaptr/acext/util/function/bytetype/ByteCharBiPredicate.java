package io.github.shiozakanaptr.acext.util.function.bytetype;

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
public interface ByteCharBiPredicate extends BiPredicate<Byte, Character> {
    boolean test(byte t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, char)
     */
    @Deprecated
    default boolean test(Byte t, Character u) {
        return this.test(t != null ? t : (byte) 0, u != null ? u : (char) 0);
    }
}
