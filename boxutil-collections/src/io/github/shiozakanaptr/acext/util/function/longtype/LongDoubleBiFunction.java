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
public interface LongDoubleBiFunction<R> extends BiFunction<Long, Double, R> {
    R apply(long t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, double)
     */
    @Deprecated
    default R apply(Long t, Double u) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (double) 0);
    }
}
