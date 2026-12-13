package io.github.shiozakanaptr.acext.util.function.bytetype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ByteToDoubleFunction extends Function<Byte, Double> {
    double apply(byte t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(byte)
     */
    @Deprecated
    default Double apply(Byte t) {
        return this.apply(t != null ? t : (byte) 0);
    }
}
