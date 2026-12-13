package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongDoubleBiOperator extends BiFunction<Long, Double, Double> {
    double apply(long t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, double)
     */
    @Deprecated
    default Double apply(Long t, Double u) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (double) 0);
    }
}
