package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoubleCharBiPredicate extends BiPredicate<Double, Character> {
    boolean test(double t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double, char)
     */
    @Deprecated
    default boolean test(Double t, Character u) {
        return this.test(t != null ? t : (double) 0, u != null ? u : (char) 0);
    }
}
