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
public interface LongLongObjTeFunction<V, R> extends TeFunction<Long, Long, V, R> {
    R apply(long t, long u, V v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, long, V)
     */
    @Deprecated
    default R apply(Long t, Long u, V v) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (long) 0, v);
    }
}
