package io.github.shiozakanaptr.acext.util.function.longtype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 * @see java.util.function.LongFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongFunction<R> extends Function<Long, R>, java.util.function.LongFunction<R> {
    R apply(long t);

    @Deprecated
    default R apply(Long t) {
        return this.apply(((Long) t).longValue());
    }
}
