package io.github.shiozakanaptr.acext.util.function.objecttype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 * @see java.util.function.ToLongFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjToLongFunction<T> extends Function<T, Long>, java.util.function.ToLongFunction<T> {
    long applyAs(T t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(T)
     */
    @Deprecated
    default Long apply(T t) {
        return this.applyAs(t);
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(T)
     */
    @Deprecated
    default long applyAsLong(T t) {
        return this.applyAs(t);
    }
}
