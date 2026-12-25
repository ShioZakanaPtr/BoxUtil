package io.github.shiozakanaptr.acext.util.function.doubletype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface DoubleToDoubleFunction extends Function<Double, Double> {
    double applyAs(double t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(double)
     */
    @Deprecated
    default Double apply(Double t) {
        return this.applyAs(((Double) t).doubleValue());
    }
}
