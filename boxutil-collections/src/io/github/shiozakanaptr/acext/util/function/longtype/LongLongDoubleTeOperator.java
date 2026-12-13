package io.github.shiozakanaptr.acext.util.function.longtype;

import io.github.shiozakanaptr.acext.util.function.TeFunction;

/**
 * Type specialization functional interface.
 *
 * @see TeFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongLongDoubleTeOperator extends TeFunction<Long, Long, Double, Double> {
    double apply(long t, long u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, long, double)
     */
    @Deprecated
    default Double apply(Long t, Long u, Double v) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (double) 0);
    }
}
