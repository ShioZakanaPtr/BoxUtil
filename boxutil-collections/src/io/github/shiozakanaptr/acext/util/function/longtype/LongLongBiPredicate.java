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
public interface LongLongBiPredicate extends BiPredicate<Long, Long> {
    boolean test(long t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, long)
     */
    @Deprecated
    default boolean test(Long t, Long u) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (long) 0);
    }
}
