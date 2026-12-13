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
public interface LongFloatBiFunction<R> extends BiFunction<Long, Float, R> {
    R apply(long t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, float)
     */
    @Deprecated
    default R apply(Long t, Float u) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (float) 0);
    }
}
