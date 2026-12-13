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
public interface FloatFloatBiPredicate extends BiPredicate<Float, Float> {
    boolean test(float t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, float)
     */
    @Deprecated
    default boolean test(Float t, Float u) {
        return this.test(t != null ? t : (float) 0, u != null ? u : (float) 0);
    }
}
