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
public interface LongDoubleBiPredicate extends BiPredicate<Long, Double> {
    boolean test(long t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, double)
     */
    @Deprecated
    default boolean test(Long t, Double u) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (double) 0);
    }
}
