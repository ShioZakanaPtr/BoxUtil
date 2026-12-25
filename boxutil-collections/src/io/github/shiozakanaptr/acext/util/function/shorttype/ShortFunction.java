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

    @Deprecated
    default R apply(Short t) {
        return this.apply(((Short) t).shortValue());
    }
}
