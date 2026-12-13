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
public interface LongIntBiPredicate extends BiPredicate<Long, Integer> {
    boolean test(long t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, int)
     */
    @Deprecated
    default boolean test(Long t, Integer u) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (int) 0);
    }
}
