package io.github.shiozakanaptr.acext.util.function.inttype;

import java.util.function.BiFunction;

/**
 * Type specialization functional interface.
 *
 * @see BiFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntDoubleBiOperator extends BiFunction<Integer, Double, Double> {
    double apply(int t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, double)
     */
    @Deprecated
    default Double apply(Integer t, Double u) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (double) 0);
    }
}
