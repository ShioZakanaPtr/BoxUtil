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
public interface LongLongLongTeOperator extends TeFunction<Long, Long, Long, Long> {
    long apply(long t, long u, long v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, long, long)
     */
    @Deprecated
    default Long apply(Long t, Long u, Long v) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (long) 0);
    }
}
