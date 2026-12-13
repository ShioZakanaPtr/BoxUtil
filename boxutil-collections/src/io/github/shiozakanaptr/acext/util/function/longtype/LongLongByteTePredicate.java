package io.github.shiozakanaptr.acext.util.function.longtype;

import io.github.shiozakanaptr.acext.util.function.TePredicate;

/**
 * Type specialization functional interface.
 *
 * @see TePredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongLongByteTePredicate extends TePredicate<Long, Long, Byte> {
    boolean test(long t, long u, byte v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, long, byte)
     */
    @Deprecated
    default boolean test(Long t, Long u, Byte v) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (byte) 0);
    }
}
