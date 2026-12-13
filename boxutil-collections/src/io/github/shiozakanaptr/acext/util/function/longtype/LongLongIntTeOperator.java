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
public interface LongLongIntTeOperator extends TeFunction<Long, Long, Integer, Integer> {
    int apply(long t, long u, int v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, long, int)
     */
    @Deprecated
    default Integer apply(Long t, Long u, Integer v) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (int) 0);
    }
}
