package io.github.shiozakanaptr.acext.util.function.inttype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 * @see java.util.function.IntToLongFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntToLongFunction extends Function<Integer, Long>, java.util.function.IntToLongFunction {
    long applyAs(int t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Long apply(Integer t) {
        return this.applyAs(((Integer) t).intValue());
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(int)
     */
    @Deprecated
    default long applyAsLong(int t) {
        return this.applyAs(t);
    }
}
