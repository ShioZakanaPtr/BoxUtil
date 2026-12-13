package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntCharBiOperator extends BiFunction<Integer, Character, Character> {
    char apply(int t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, char)
     */
    @Deprecated
    default Character apply(Integer t, Character u) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (char) 0);
    }
}
