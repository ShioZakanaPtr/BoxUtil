package io.github.shiozakanaptr.acext.util.function.bytetype;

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
public interface ByteFloatBiPredicate extends BiPredicate<Byte, Float> {
    boolean test(byte t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, float)
     */
    @Deprecated
    default boolean test(Byte t, Float u) {
        return this.test(t != null ? t : (byte) 0, u != null ? u : (float) 0);
    }
}
