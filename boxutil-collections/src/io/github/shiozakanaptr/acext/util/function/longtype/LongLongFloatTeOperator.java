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
public interface LongLongFloatTeOperator extends TeFunction<Long, Long, Float, Float> {
    float apply(long t, long u, float v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, long, float)
     */
    @Deprecated
    default Float apply(Long t, Long u, Float v) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (float) 0);
    }
}
