package io.github.shiozakanaptr.acext.util.function.objecttype;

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
public interface ObjDoubleBiOperator<T> extends BiFunction<T, Double, Double> {
    double apply(T t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T, double)
     */
    @Deprecated
    default Double apply(T t, Double u) {
        return this.apply(t, u != null ? u : (double) 0);
    }
}
