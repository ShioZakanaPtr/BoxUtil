package io.github.shiozakanaptr.acext.util.function.objecttype;

import java.util.function.ToLongFunction;

/**
 * Type specialization functional interface.
 *
 * @see ToLongFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjToLongFunction<T> extends ToLongFunction<T> {
    long apply(T t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T)
     */
    @Deprecated
    default long applyAsLong(T t) {
        return this.apply(t);
    }
}
