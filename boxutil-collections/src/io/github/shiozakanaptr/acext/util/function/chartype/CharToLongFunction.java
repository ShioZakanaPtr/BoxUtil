package io.github.shiozakanaptr.acext.util.function.chartype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharToLongFunction extends Function<Character, Long> {
    long applyAs(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(char)
     */
    @Deprecated
    default Long apply(Character t) {
        return this.applyAs(((Character) t).charValue());
    }
}
