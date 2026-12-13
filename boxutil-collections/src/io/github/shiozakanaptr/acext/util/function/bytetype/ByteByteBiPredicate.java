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
public interface ByteByteBiPredicate extends BiPredicate<Byte, Byte> {
    boolean test(byte t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, byte)
     */
    @Deprecated
    default boolean test(Byte t, Byte u) {
        return this.test(t != null ? t : (byte) 0, u != null ? u : (byte) 0);
    }
}
