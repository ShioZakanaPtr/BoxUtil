package io.github.shiozakanaptr.acext.util.function.objecttype;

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
public interface ObjCharBiFunction<T, R> extends BiFunction<T, Character, R> {
    R apply(T t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T, char)
     */
    @Deprecated
    default R apply(T t, Character u) {
        return this.apply(t, u != null ? u : (char) 0);
    }
}
