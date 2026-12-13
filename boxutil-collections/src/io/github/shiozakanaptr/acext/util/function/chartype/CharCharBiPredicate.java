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
public interface CharCharBiPredicate extends BiPredicate<Character, Character> {
    boolean test(char t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, char)
     */
    @Deprecated
    default boolean test(Character t, Character u) {
        return this.test(t != null ? t : (char) 0, u != null ? u : (char) 0);
    }
}
