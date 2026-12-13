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
public interface FloatByteBiPredicate extends BiPredicate<Float, Byte> {
    boolean test(float t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float, byte)
     */
    @Deprecated
    default boolean test(Float t, Byte u) {
        return this.test(t != null ? t : (float) 0, u != null ? u : (byte) 0);
    }
}
