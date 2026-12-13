package io.github.shiozakanaptr.acext.util.function.chartype;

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
public interface CharObjBiPredicate<U> extends BiPredicate<Character, U> {
    boolean test(char t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char, U)
     */
    @Deprecated
    default boolean test(Character t, U u) {
        return this.test(t != null ? t : (char) 0, u);
    }
}
