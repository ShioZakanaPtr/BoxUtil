package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntFloatBiPredicate extends BiPredicate<Integer, Float> {
    boolean test(int t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, float)
     */
    @Deprecated
    default boolean test(Integer t, Float u) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (float) 0);
    }
}
