package io.github.shiozakanaptr.acext.util.function.bytetype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ByteToLongFunction extends Function<Byte, Long> {
    long apply(byte t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(byte)
     */
    @Deprecated
    default Long apply(Byte t) {
        return this.apply(t != null ? t : (byte) 0);
    }
}
