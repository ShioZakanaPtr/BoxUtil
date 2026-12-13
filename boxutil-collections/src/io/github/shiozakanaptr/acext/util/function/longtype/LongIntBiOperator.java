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
public interface LongIntBiOperator extends BiFunction<Long, Integer, Integer> {
    int apply(long t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, int)
     */
    @Deprecated
    default Integer apply(Long t, Integer u) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (int) 0);
    }
}
