package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntIntIntTePredicate extends TePredicate<Integer, Integer, Integer> {
    boolean test(int t, int u, int v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, int, int)
     */
    @Deprecated
    default boolean test(Integer t, Integer u, Integer v) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (int) 0);
    }
}
