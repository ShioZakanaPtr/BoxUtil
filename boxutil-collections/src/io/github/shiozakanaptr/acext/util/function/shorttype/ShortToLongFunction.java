package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortToLongFunction extends Function<Short, Long> {
    long applyAs(short t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(short)
     */
    @Deprecated
    default Long apply(Short t) {
        return this.applyAs(((Short) t).shortValue());
    }
}
