package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoubleIntBiOperator extends BiFunction<Double, Integer, Integer> {
    int apply(double t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(double, int)
     */
    @Deprecated
    default Integer apply(Double t, Integer u) {
        return this.apply(t != null ? t : (double) 0, u != null ? u : (int) 0);
    }
}
