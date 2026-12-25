package io.github.shiozakanaptr.acext.util.function.inttype;

import io.github.shiozakanaptr.acext.util.function.TeFunction;

/**
 * Type specialization functional interface.
 *
 * @see TeFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntIntCharTeOperator extends TeFunction<Integer, Integer, Character, Character> {
    char apply(int t, int u, char v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, char)
     */
    @Deprecated
    default Character apply(Integer t, Integer u, Character v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (char) 0);
    }
}
