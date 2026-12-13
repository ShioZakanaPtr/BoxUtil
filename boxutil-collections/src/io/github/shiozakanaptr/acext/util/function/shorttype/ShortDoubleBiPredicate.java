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
public interface ShortDoubleBiPredicate extends BiPredicate<Short, Double> {
    boolean test(short t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, double)
     */
    @Deprecated
    default boolean test(Short t, Double u) {
        return this.test(t != null ? t : (short) 0, u != null ? u : (double) 0);
    }
}
