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
public interface DoubleDoubleBiPredicate extends BiPredicate<Double, Double> {
    boolean test(double t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double, double)
     */
    @Deprecated
    default boolean test(Double t, Double u) {
        return this.test(t != null ? t : (double) 0, u != null ? u : (double) 0);
    }
}
