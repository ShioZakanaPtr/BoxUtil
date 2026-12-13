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
public interface ObjDoubleBiPredicate<T> extends BiPredicate<T, Double> {
    boolean test(T t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, double)
     */
    @Deprecated
    default boolean test(T t, Double u) {
        return this.test(t, u != null ? u : (double) 0);
    }
}
