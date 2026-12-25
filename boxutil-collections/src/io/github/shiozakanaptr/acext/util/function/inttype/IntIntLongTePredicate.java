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
public interface IntIntLongTePredicate extends TePredicate<Integer, Integer, Long> {
    boolean test(int t, int u, long v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, int, long)
     */
    @Deprecated
    default boolean test(Integer t, Integer u, Long v) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (long) 0);
    }
}
