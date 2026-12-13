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
public interface ObjObjFloatTePredicate<T, U> extends TePredicate<T, U, Float> {
    boolean test(T t, U u, float v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, U, float)
     */
    @Deprecated
    default boolean test(T t, U u, Float v) {
        return this.test(t, u, v != null ? v : (float) 0);
    }
}
