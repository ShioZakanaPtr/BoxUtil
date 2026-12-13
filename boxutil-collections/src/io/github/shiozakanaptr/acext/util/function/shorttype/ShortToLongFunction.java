package io.github.shiozakanaptr.acext.util.function.shorttype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ShortToLongFunction extends Function<Short, Long> {
    long apply(short t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(short)
     */
    @Deprecated
    default Long apply(Short t) {
        return this.apply(t != null ? t : (short) 0);
    }
}
