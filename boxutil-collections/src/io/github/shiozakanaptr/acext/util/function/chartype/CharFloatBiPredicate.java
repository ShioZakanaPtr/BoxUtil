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
public interface CharFloatBiPredicate extends BiPredicate<Character, Float> {
    boolean test(char t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, float)
     */
    @Deprecated
    default boolean test(Character t, Float u) {
        return this.test(t != null ? t : (char) 0, u != null ? u : (float) 0);
    }
}
