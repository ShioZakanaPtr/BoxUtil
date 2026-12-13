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
public interface CharShortBiPredicate extends BiPredicate<Character, Short> {
    boolean test(char t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, short)
     */
    @Deprecated
    default boolean test(Character t, Short u) {
        return this.test(t != null ? t : (char) 0, u != null ? u : (short) 0);
    }
}
