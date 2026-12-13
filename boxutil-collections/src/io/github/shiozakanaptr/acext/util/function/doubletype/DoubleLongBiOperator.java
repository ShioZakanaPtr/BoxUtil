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
public interface DoubleLongBiOperator extends BiFunction<Double, Long, Long> {
    long apply(double t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(double, long)
     */
    @Deprecated
    default Long apply(Double t, Long u) {
        return this.apply(t != null ? t : (double) 0, u != null ? u : (long) 0);
    }
}
