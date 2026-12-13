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
public interface ByteDoubleBiPredicate extends BiPredicate<Byte, Double> {
    boolean test(byte t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, double)
     */
    @Deprecated
    default boolean test(Byte t, Double u) {
        return this.test(t != null ? t : (byte) 0, u != null ? u : (double) 0);
    }
}
