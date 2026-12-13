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
public interface ObjFloatBiPredicate<T> extends BiPredicate<T, Float> {
    boolean test(T t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, float)
     */
    @Deprecated
    default boolean test(T t, Float u) {
        return this.test(t, u != null ? u : (float) 0);
    }
}
