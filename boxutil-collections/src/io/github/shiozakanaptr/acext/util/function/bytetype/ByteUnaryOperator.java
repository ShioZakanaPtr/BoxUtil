package io.github.shiozakanaptr.acext.util.function.bytetype;

import java.util.function.UnaryOperator;

/**
 * Type specialization functional interface.
 *
 * @see UnaryOperator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ByteUnaryOperator extends UnaryOperator<Byte> {
    byte apply(byte t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(byte)
     */
    @Deprecated
    default Byte apply(Byte t) {
        return this.apply(t != null ? t : (byte) 0);
    }
}
