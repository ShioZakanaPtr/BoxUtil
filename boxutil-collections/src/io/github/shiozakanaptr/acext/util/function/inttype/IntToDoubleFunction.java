package io.github.shiozakanaptr.acext.util.function.inttype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 * @see java.util.function.IntToDoubleFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntToDoubleFunction extends Function<Integer, Double>, java.util.function.IntToDoubleFunction {
    double applyAs(int t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Double apply(Integer t) {
        return this.applyAs(((Integer) t).intValue());
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(int)
     */
    @Deprecated
    default double applyAsDouble(int t) {
        return this.applyAs(t);
    }
}
