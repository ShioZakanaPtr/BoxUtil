package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortByteBiPredicate extends BiPredicate<Short, Byte> {
    boolean test(short t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, byte)
     */
    @Deprecated
    default boolean test(Short t, Byte u) {
        return this.test(t != null ? t : (short) 0, u != null ? u : (byte) 0);
    }
}
