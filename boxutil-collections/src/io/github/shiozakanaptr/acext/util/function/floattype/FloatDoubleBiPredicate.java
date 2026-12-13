package io.github.shiozakanaptr.acext.util.function.floattype;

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
public interface FloatDoubleBiPredicate extends BiPredicate<Float, Double> {
    boolean test(float t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, double)
     */
    @Deprecated
    default boolean test(Float t, Double u) {
        return this.test(t != null ? t : (float) 0, u != null ? u : (double) 0);
    }
}
