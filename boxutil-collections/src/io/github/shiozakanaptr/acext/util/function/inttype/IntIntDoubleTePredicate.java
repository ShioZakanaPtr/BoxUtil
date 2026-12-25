package io.github.shiozakanaptr.acext.util.function.inttype;

import io.github.shiozakanaptr.acext.util.function.TePredicate;

/**
 * Type specialization functional interface.
 *
 * @see TePredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntIntDoubleTePredicate extends TePredicate<Integer, Integer, Double> {
    boolean test(int t, int u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, int, double)
     */
    @Deprecated
    default boolean test(Integer t, Integer u, Double v) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (double) 0);
    }
}
