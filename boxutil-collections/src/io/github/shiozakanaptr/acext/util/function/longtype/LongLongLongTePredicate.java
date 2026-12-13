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
public interface LongLongLongTePredicate extends TePredicate<Long, Long, Long> {
    boolean test(long t, long u, long v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, long, long)
     */
    @Deprecated
    default boolean test(Long t, Long u, Long v) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (long) 0);
    }
}
