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
public interface LongShortBiPredicate extends BiPredicate<Long, Short> {
    boolean test(long t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, short)
     */
    @Deprecated
    default boolean test(Long t, Short u) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (short) 0);
    }
}
