package io.github.shiozakanaptr.acext.util.function.objecttype;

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
public interface ObjCharBiPredicate<T> extends BiPredicate<T, Character> {
    boolean test(T t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, char)
     */
    @Deprecated
    default boolean test(T t, Character u) {
        return this.test(t, u != null ? u : (char) 0);
    }
}
