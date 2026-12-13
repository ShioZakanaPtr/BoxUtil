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
public interface FloatObjBiPredicate<U> extends BiPredicate<Float, U> {
    boolean test(float t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, U)
     */
    @Deprecated
    default boolean test(Float t, U u) {
        return this.test(t != null ? t : (float) 0, u);
    }
}
