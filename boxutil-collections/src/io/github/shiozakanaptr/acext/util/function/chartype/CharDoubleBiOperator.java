package io.github.shiozakanaptr.acext.util.function.chartype;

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
public interface CharDoubleBiOperator extends BiFunction<Character, Double, Double> {
    double apply(char t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(char, double)
     */
    @Deprecated
    default Double apply(Character t, Double u) {
        return this.apply(t != null ? t : (char) 0, u != null ? u : (double) 0);
    }
}
