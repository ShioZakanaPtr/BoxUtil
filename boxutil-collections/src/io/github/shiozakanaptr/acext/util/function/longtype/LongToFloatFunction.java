package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongToFloatFunction extends Function<Long, Float> {
    float applyAs(long t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Float apply(Long t) {
        return this.applyAs(((Long) t).longValue());
    }
}
