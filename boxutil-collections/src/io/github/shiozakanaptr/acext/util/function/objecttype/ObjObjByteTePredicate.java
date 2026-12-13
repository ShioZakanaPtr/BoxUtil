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
public interface ObjObjByteTePredicate<T, U> extends TePredicate<T, U, Byte> {
    boolean test(T t, U u, byte v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, U, byte)
     */
    @Deprecated
    default boolean test(T t, U u, Byte v) {
        return this.test(t, u, v != null ? v : (byte) 0);
    }
}
