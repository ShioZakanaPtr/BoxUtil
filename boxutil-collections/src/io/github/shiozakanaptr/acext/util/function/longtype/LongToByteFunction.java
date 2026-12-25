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
public interface LongToByteFunction extends Function<Long, Byte> {
    byte applyAs(long t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Byte apply(Long t) {
        return this.applyAs(((Long) t).longValue());
    }
}
