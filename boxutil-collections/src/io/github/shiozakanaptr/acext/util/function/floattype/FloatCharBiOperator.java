package io.github.shiozakanaptr.acext.util.function.floattype;

import java.util.function.BiFunction;

/**
 * Type specialization functional interface.
 *
 * @see BiFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface FloatCharBiOperator extends BiFunction<Float, Character, Character> {
    char apply(float t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(float, char)
     */
    @Deprecated
    default Character apply(Float t, Character u) {
        return this.apply(t != null ? t : (float) 0, u != null ? u : (char) 0);
    }
}
