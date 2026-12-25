package io.github.shiozakanaptr.acext.util.function.doubletype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 * @see java.util.function.DoubleFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface DoubleFunction<R> extends Function<Double, R>, java.util.function.DoubleFunction<R> {
    R apply(double t);

    @Deprecated
    default R apply(Double t) {
        return this.apply(((Double) t).doubleValue());
    }
}
