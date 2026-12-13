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
public interface IntCharBiPredicate extends BiPredicate<Integer, Character> {
    boolean test(int t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, char)
     */
    @Deprecated
    default boolean test(Integer t, Character u) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (char) 0);
    }
}
