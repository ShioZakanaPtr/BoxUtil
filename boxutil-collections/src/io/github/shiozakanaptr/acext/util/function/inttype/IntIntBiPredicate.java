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
public interface IntIntBiPredicate extends BiPredicate<Integer, Integer> {
    boolean test(int t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, int)
     */
    @Deprecated
    default boolean test(Integer t, Integer u) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (int) 0);
    }
}
