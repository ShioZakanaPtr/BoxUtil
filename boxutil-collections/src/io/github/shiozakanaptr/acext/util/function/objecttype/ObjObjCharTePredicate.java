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
public interface ObjObjCharTePredicate<T, U> extends TePredicate<T, U, Character> {
    boolean test(T t, U u, char v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, U, char)
     */
    @Deprecated
    default boolean test(T t, U u, Character v) {
        return this.test(t, u, v != null ? v : (char) 0);
    }
}
