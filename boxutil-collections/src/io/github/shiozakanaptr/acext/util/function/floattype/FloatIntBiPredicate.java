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
public interface FloatIntBiPredicate extends BiPredicate<Float, Integer> {
    boolean test(float t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, int)
     */
    @Deprecated
    default boolean test(Float t, Integer u) {
        return this.test(t != null ? t : (float) 0, u != null ? u : (int) 0);
    }
}
