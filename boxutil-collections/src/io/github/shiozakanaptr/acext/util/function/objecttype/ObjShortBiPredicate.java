package io.github.shiozakanaptr.acext.util.function.objecttype;

import java.util.function.BiPredicate;

/**
 * Type specialization functional interface.
 *
 * @see BiPredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjShortBiPredicate<T> extends BiPredicate<T, Short> {
    boolean test(T t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, short)
     */
    @Deprecated
    default boolean test(T t, Short u) {
        return this.test(t, u != null ? u : (short) 0);
    }
}
