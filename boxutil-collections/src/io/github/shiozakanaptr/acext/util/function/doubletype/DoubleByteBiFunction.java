package io.github.shiozakanaptr.acext.util.function.doubletype;

import java.util.function.BiFunction;

/**
 * Type specialization functional interface.
 *
 * @see BiFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface DoubleByteBiFunction<R> extends BiFunction<Double, Byte, R> {
    R apply(double t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(double, byte)
     */
    @Deprecated
    default R apply(Double t, Byte u) {
        return this.apply(t != null ? t : (double) 0, u != null ? u : (byte) 0);
    }
}
