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
public interface ByteIntBiPredicate extends BiPredicate<Byte, Integer> {
    boolean test(byte t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, int)
     */
    @Deprecated
    default boolean test(Byte t, Integer u) {
        return this.test(t != null ? t : (byte) 0, u != null ? u : (int) 0);
    }
}
