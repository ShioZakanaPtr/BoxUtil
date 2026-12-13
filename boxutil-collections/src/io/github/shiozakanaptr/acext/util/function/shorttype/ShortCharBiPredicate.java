package io.github.shiozakanaptr.acext.util.function.shorttype;

import java.util.function.BiPredicate;

/**
 * Type specialization functional interface.
 *
 * @see BiPredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ShortCharBiPredicate extends BiPredicate<Short, Character> {
    boolean test(short t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, char)
     */
    @Deprecated
    default boolean test(Short t, Character u) {
        return this.test(t != null ? t : (short) 0, u != null ? u : (char) 0);
    }
}
