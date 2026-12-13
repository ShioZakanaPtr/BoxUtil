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
public interface ByteShortBiPredicate extends BiPredicate<Byte, Short> {
    boolean test(byte t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, short)
     */
    @Deprecated
    default boolean test(Byte t, Short u) {
        return this.test(t != null ? t : (byte) 0, u != null ? u : (short) 0);
    }
}
