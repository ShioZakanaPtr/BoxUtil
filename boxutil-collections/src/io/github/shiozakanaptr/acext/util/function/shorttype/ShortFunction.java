package io.github.shiozakanaptr.acext.util.function.shorttype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ShortFunction<R> extends Function<Short, R> {
    R apply(short t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(short)
     */
    @Deprecated
    default R apply(Short t) {
        return this.apply(t != null ? t : (short) 0);
    }
}
