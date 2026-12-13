package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongByteBiOperator extends BiFunction<Long, Byte, Byte> {
    byte apply(long t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, byte)
     */
    @Deprecated
    default Byte apply(Long t, Byte u) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (byte) 0);
    }
}
