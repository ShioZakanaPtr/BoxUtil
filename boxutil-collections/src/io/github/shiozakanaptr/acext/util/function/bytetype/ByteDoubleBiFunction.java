package io.github.shiozakanaptr.acext.util.function.bytetype;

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
public interface ByteDoubleBiFunction<R> extends BiFunction<Byte, Double, R> {
    R apply(byte t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(byte, double)
     */
    @Deprecated
    default R apply(Byte t, Double u) {
        return this.apply(t != null ? t : (byte) 0, u != null ? u : (double) 0);
    }
}
