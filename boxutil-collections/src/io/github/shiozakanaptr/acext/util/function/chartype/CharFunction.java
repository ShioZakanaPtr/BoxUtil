package io.github.shiozakanaptr.acext.util.function.chartype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharFunction<R> extends Function<Character, R> {
    R apply(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(char)
     */
    @Deprecated
    default R apply(Character t) {
        return this.apply(t != null ? t : (char) 0);
    }
}
