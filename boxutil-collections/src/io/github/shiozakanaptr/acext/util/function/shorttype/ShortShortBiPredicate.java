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
public interface ShortShortBiPredicate extends BiPredicate<Short, Short> {
    boolean test(short t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, short)
     */
    @Deprecated
    default boolean test(Short t, Short u) {
        return this.test(t != null ? t : (short) 0, u != null ? u : (short) 0);
    }
}
