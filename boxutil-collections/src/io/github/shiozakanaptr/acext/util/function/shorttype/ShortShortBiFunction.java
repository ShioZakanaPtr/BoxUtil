package io.github.shiozakanaptr.acext.util.function.shorttype;

import java.util.function.BiFunction;

/**
 * Type specialization functional interface.
 *
 * @see BiFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ShortShortBiFunction<R> extends BiFunction<Short, Short, R> {
    R apply(short t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(short, short)
     */
    @Deprecated
    default R apply(Short t, Short u) {
        return this.apply(t != null ? t : (short) 0, u != null ? u : (short) 0);
    }
}
