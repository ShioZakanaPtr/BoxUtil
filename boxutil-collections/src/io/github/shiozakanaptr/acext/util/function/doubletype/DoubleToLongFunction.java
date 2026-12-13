package io.github.shiozakanaptr.acext.util.function.doubletype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface DoubleToLongFunction extends Function<Double, Long> {
    long apply(double t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(double)
     */
    @Deprecated
    default Long apply(Double t) {
        return this.apply(t != null ? t : (double) 0);
    }
}
