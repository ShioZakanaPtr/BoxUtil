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
public interface LongLongShortTeOperator extends TeFunction<Long, Long, Short, Short> {
    short apply(long t, long u, short v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, long, short)
     */
    @Deprecated
    default Short apply(Long t, Long u, Short v) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (short) 0);
    }
}
