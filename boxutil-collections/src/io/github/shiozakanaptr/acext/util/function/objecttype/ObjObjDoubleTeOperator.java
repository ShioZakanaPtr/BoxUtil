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
public interface ObjObjDoubleTeOperator<T, U> extends TeFunction<T, U, Double, Double> {
    double apply(T t, U u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T, U, double)
     */
    @Deprecated
    default Double apply(T t, U u, Double v) {
        return this.apply(t, u, v != null ? v : (double) 0);
    }
}
