package io.github.shiozakanaptr.acext.util.function.floattype;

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
public interface FloatCharBiPredicate extends BiPredicate<Float, Character> {
    boolean test(float t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, char)
     */
    @Deprecated
    default boolean test(Float t, Character u) {
        return this.test(t != null ? t : (float) 0, u != null ? u : (char) 0);
    }
}
