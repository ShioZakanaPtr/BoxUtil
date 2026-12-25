package io.github.shiozakanaptr.acext.util.function.doubletype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 * @see java.util.function.DoubleToIntFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface DoubleToIntFunction extends Function<Double, Integer>, java.util.function.DoubleToIntFunction {
    int applyAs(double t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(double)
     */
    @Deprecated
    default Integer apply(Double t) {
        return this.applyAs(((Double) t).doubleValue());
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(double)
     */
    @Deprecated
    default int applyAsInt(double t) {
        return this.applyAs(t);
    }
}
