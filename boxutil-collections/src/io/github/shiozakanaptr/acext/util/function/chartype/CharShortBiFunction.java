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
public interface CharShortBiFunction<R> extends BiFunction<Character, Short, R> {
    R apply(char t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(char, short)
     */
    @Deprecated
    default R apply(Character t, Short u) {
        return this.apply(t != null ? t : (char) 0, u != null ? u : (short) 0);
    }
}
