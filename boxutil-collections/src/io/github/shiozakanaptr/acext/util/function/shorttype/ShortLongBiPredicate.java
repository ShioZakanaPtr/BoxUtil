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
public interface ShortLongBiPredicate extends BiPredicate<Short, Long> {
    boolean test(short t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, long)
     */
    @Deprecated
    default boolean test(Short t, Long u) {
        return this.test(t != null ? t : (short) 0, u != null ? u : (long) 0);
    }
}
