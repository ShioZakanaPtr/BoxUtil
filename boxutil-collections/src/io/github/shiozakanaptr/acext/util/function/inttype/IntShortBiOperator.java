package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntShortBiOperator extends BiFunction<Integer, Short, Short> {
    short apply(int t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, short)
     */
    @Deprecated
    default Short apply(Integer t, Short u) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (short) 0);
    }
}
