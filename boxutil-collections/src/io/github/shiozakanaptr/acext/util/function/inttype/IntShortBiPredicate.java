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
public interface IntShortBiPredicate extends BiPredicate<Integer, Short> {
    boolean test(int t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, short)
     */
    @Deprecated
    default boolean test(Integer t, Short u) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (short) 0);
    }
}
