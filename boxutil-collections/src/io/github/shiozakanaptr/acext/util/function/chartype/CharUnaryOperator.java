package io.github.shiozakanaptr.acext.util.function.chartype;

import java.util.function.UnaryOperator;

/**
 * Type specialization functional interface.
 *
 * @see UnaryOperator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharUnaryOperator extends UnaryOperator<Character> {
    char apply(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(char)
     */
    @Deprecated
    default Character apply(Character t) {
        return this.apply(t != null ? t : (char) 0);
    }
}
