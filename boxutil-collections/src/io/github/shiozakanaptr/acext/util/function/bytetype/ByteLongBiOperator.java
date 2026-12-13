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
public interface ByteLongBiOperator extends BiFunction<Byte, Long, Long> {
    long apply(byte t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(byte, long)
     */
    @Deprecated
    default Long apply(Byte t, Long u) {
        return this.apply(t != null ? t : (byte) 0, u != null ? u : (long) 0);
    }
}
