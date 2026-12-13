package io.github.shiozakanaptr.acext.util.function.objecttype;

import io.github.shiozakanaptr.acext.util.function.TePredicate;

/**
 * Type specialization functional interface.
 *
 * @see TePredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjObjDoubleTePredicate<T, U> extends TePredicate<T, U, Double> {
    boolean test(T t, U u, double v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, U, double)
     */
    @Deprecated
    default boolean test(T t, U u, Double v) {
        return this.test(t, u, v != null ? v : (double) 0);
    }
}
