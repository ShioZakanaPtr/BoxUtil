package io.github.shiozakanaptr.acext.util.function.floattype;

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
public interface FloatShortBiPredicate extends BiPredicate<Float, Short> {
    boolean test(float t, short u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, short)
     */
    @Deprecated
    default boolean test(Float t, Short u) {
        return this.test(t != null ? t : (float) 0, u != null ? u : (short) 0);
    }
}
