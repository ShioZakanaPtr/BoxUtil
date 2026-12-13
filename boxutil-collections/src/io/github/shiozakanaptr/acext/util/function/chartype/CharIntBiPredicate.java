package io.github.shiozakanaptr.acext.util.function.chartype;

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
public interface CharIntBiPredicate extends BiPredicate<Character, Integer> {
    boolean test(char t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, int)
     */
    @Deprecated
    default boolean test(Character t, Integer u) {
        return this.test(t != null ? t : (char) 0, u != null ? u : (int) 0);
    }
}
