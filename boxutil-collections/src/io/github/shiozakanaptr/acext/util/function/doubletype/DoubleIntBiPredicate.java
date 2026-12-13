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
public interface DoubleIntBiPredicate extends BiPredicate<Double, Integer> {
    boolean test(double t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double, int)
     */
    @Deprecated
    default boolean test(Double t, Integer u) {
        return this.test(t != null ? t : (double) 0, u != null ? u : (int) 0);
    }
}
