package io.github.shiozakanaptr.acext.util.function.objecttype;

import io.github.shiozakanaptr.acext.util.function.TeFunction;

/**
 * Type specialization functional interface.
 *
 * @see TeFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjObjDoubleTeFunction<T, U, R> extends TeFunction<T, U, Double, R> {
    R apply(T t, U u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T, U, double)
     */
    @Deprecated
    default R apply(T t, U u, Double v) {
        return this.apply(t, u, v != null ? v : (double) 0);
    }
}
