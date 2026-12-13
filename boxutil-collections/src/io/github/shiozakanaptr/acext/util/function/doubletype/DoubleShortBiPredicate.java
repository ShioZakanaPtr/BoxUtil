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
public interface DoubleShortBiPredicate extends BiPredicate<Double, Short> {
    boolean test(double t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double, short)
     */
    @Deprecated
    default boolean test(Double t, Short u) {
        return this.test(t != null ? t : (double) 0, u != null ? u : (short) 0);
    }
}
