package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntByteBiPredicate extends BiPredicate<Integer, Byte> {
    boolean test(int t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, byte)
     */
    @Deprecated
    default boolean test(Integer t, Byte u) {
        return this.test(t != null ? t : (int) 0, u != null ? u : (byte) 0);
    }
}
