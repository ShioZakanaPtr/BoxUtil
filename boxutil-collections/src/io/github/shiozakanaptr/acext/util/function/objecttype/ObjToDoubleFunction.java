package io.github.shiozakanaptr.acext.util.function.objecttype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 * @see java.util.function.ToDoubleFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjToDoubleFunction<T> extends Function<T, Double>, java.util.function.ToDoubleFunction<T> {
    double applyAs(T t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(T)
     */
    @Deprecated
    default Double apply(T t) {
        return this.applyAs(t);
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(T)
     */
    @Deprecated
    default double applyAsDouble(T t) {
        return this.applyAs(t);
    }
}
