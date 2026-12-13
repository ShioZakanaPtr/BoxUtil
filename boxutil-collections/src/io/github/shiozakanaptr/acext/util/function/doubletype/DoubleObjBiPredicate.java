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
public interface DoubleObjBiPredicate<U> extends BiPredicate<Double, U> {
    boolean test(double t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double, U)
     */
    @Deprecated
    default boolean test(Double t, U u) {
        return this.test(t != null ? t : (double) 0, u);
    }
}
