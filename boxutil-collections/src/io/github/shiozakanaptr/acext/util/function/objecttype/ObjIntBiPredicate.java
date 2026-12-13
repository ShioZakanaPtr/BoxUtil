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
public interface ObjIntBiPredicate<T> extends BiPredicate<T, Integer> {
    boolean test(T t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, int)
     */
    @Deprecated
    default boolean test(T t, Integer u) {
        return this.test(t, u != null ? u : (int) 0);
    }
}
