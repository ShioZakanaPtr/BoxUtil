package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntDoubleBiPredicate extends BiPredicate<Integer, Double> {
    boolean test(int t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, double)
     */
    @Deprecated
    default boolean test(Integer t, Double u) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (double) 0);
    }
}
