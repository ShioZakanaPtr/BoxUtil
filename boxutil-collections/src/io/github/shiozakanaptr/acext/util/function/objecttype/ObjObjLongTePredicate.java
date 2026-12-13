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
public interface ObjObjLongTePredicate<T, U> extends TePredicate<T, U, Long> {
    boolean test(T t, U u, long v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, U, long)
     */
    @Deprecated
    default boolean test(T t, U u, Long v) {
        return this.test(t, u, v != null ? v : (long) 0);
    }
}
