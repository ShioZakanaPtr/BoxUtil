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
public interface CharToShortFunction extends Function<Character, Short> {
    short applyAs(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(char)
     */
    @Deprecated
    default Short apply(Character t) {
        return this.applyAs(((Character) t).charValue());
    }
}
