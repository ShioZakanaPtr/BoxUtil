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
public interface CharLongBiPredicate extends BiPredicate<Character, Long> {
    boolean test(char t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, long)
     */
    @Deprecated
    default boolean test(Character t, Long u) {
        return this.test(t != null ? t : (char) 0, u != null ? u : (long) 0);
    }
}
