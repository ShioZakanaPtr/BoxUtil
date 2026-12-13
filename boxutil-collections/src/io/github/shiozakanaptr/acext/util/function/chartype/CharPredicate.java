package io.github.shiozakanaptr.acext.util.function.chartype;

import java.util.function.Predicate;

/**
 * Type specialization functional interface.
 *
 * @see Predicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharPredicate extends Predicate<Character> {
    boolean test(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char)
     */
    @Deprecated
    default boolean test(Character t) {
        return this.test(t != null ? t : (char) 0);
    }
}
