package io.github.shiozakanaptr.acext.util.function.inttype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 * @see java.util.function.IntFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntFunction<R> extends Function<Integer, R>, java.util.function.IntFunction<R> {
    R apply(int t);

    @Deprecated
    default R apply(Integer t) {
        return this.apply(((Integer) t).intValue());
    }
}
