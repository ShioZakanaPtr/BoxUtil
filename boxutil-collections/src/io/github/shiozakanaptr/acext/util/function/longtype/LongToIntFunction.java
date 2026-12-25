package io.github.shiozakanaptr.acext.util.function.longtype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 * @see java.util.function.LongToIntFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongToIntFunction extends Function<Long, Integer>, java.util.function.LongToIntFunction {
    int applyAs(long t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Integer apply(Long t) {
        return this.applyAs(((Long) t).longValue());
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(long)
     */
    @Deprecated
    default int applyAsInt(long t) {
        return this.applyAs(t);
    }
}
