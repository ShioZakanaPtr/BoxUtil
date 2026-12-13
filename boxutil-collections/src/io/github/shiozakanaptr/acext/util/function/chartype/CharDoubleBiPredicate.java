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
public interface CharDoubleBiPredicate extends BiPredicate<Character, Double> {
    boolean test(char t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, double)
     */
    @Deprecated
    default boolean test(Character t, Double u) {
        return this.test(t != null ? t : (char) 0, u != null ? u : (double) 0);
    }
}
