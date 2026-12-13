package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongByteBiPredicate extends BiPredicate<Long, Byte> {
    boolean test(long t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, byte)
     */
    @Deprecated
    default boolean test(Long t, Byte u) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (byte) 0);
    }
}
