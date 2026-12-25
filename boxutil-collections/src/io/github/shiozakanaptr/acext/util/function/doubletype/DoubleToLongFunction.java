package io.github.shiozakanaptr.acext.util.function.doubletype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 * @see java.util.function.DoubleToLongFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface DoubleToLongFunction extends Function<Double, Long>, java.util.function.DoubleToLongFunction {
    long applyAs(double t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(double)
     */
    @Deprecated
    default Long apply(Double t) {
        return this.applyAs(((Double) t).doubleValue());
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(double)
     */
    @Deprecated
    default long applyAsLong(double t) {
        return this.applyAs(t);
    }
}
