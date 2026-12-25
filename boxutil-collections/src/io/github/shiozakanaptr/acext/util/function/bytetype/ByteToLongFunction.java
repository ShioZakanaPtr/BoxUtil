package io.github.shiozakanaptr.acext.util.function.bytetype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ByteToLongFunction extends Function<Byte, Long> {
    long applyAs(byte t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(byte)
     */
    @Deprecated
    default Long apply(Byte t) {
        return this.applyAs(((Byte) t).byteValue());
    }
}
