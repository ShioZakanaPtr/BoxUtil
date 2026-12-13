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
public interface FloatLongBiPredicate extends BiPredicate<Float, Long> {
    boolean test(float t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, long)
     */
    @Deprecated
    default boolean test(Float t, Long u) {
        return this.test(t != null ? t : (float) 0, u != null ? u : (long) 0);
    }
}
