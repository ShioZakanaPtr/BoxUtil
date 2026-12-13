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
public interface ShortIntBiPredicate extends BiPredicate<Short, Integer> {
    boolean test(short t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, int)
     */
    @Deprecated
    default boolean test(Short t, Integer u) {
        return this.test(t != null ? t : (short) 0, u != null ? u : (int) 0);
    }
}
