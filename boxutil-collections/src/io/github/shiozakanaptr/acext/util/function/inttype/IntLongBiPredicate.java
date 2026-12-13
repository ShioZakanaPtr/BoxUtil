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
public interface IntLongBiPredicate extends BiPredicate<Integer, Long> {
    boolean test(int t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, long)
     */
    @Deprecated
    default boolean test(Integer t, Long u) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (long) 0);
    }
}
