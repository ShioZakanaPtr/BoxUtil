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
public interface ObjObjIntTePredicate<T, U> extends TePredicate<T, U, Integer> {
    boolean test(T t, U u, int v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, U, int)
     */
    @Deprecated
    default boolean test(T t, U u, Integer v) {
        return this.test(t, u, v != null ? v : (int) 0);
    }
}
