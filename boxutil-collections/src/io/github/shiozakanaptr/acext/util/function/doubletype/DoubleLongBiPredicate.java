package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoubleLongBiPredicate extends BiPredicate<Double, Long> {
    boolean test(double t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double, long)
     */
    @Deprecated
    default boolean test(Double t, Long u) {
        return this.test(t != null ? t : (double) 0, u != null ? u : (long) 0);
    }
}
