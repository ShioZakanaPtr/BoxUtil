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
public interface ByteLongBiPredicate extends BiPredicate<Byte, Long> {
    boolean test(byte t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, long)
     */
    @Deprecated
    default boolean test(Byte t, Long u) {
        return this.test(t != null ? t : (byte) 0, u != null ? u : (long) 0);
    }
}
