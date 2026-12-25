package io.github.shiozakanaptr.acext.util.function.longtype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 * @see java.util.function.LongToDoubleFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongToDoubleFunction extends Function<Long, Double>, java.util.function.LongToDoubleFunction {
    double applyAs(long t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Double apply(Long t) {
        return this.applyAs(((Long) t).longValue());
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(long)
     */
    @Deprecated
    default double applyAsDouble(long t) {
        return this.applyAs(t);
    }
}
