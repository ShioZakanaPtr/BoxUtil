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
public interface DoubleFloatBiPredicate extends BiPredicate<Double, Float> {
    boolean test(double t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double, float)
     */
    @Deprecated
    default boolean test(Double t, Float u) {
        return this.test(t != null ? t : (double) 0, u != null ? u : (float) 0);
    }
}
