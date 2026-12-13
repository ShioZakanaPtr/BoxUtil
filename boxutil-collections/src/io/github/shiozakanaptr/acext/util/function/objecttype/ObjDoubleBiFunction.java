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
public interface ObjDoubleBiFunction<T, R> extends BiFunction<T, Double, R> {
    R apply(T t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T, double)
     */
    @Deprecated
    default R apply(T t, Double u) {
        return this.apply(t, u != null ? u : (double) 0);
    }
}
