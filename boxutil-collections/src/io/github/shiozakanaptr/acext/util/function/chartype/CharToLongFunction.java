package io.github.shiozakanaptr.acext.util.function.chartype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharToLongFunction extends Function<Character, Long> {
    long apply(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(char)
     */
    @Deprecated
    default Long apply(Character t) {
        return this.apply(t != null ? t : (char) 0);
    }
}
