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
public interface ObjLongBiPredicate<T> extends BiPredicate<T, Long> {
    boolean test(T t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, long)
     */
    @Deprecated
    default boolean test(T t, Long u) {
        return this.test(t, u != null ? u : (long) 0);
    }
}
