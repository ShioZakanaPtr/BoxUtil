package io.github.shiozakanaptr.acext.util.function.inttype;

import io.github.shiozakanaptr.acext.util.function.TeFunction;

/**
 * Type specialization functional interface.
 *
 * @see TeFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntIntByteTeOperator extends TeFunction<Integer, Integer, Byte, Byte> {
    byte apply(int t, int u, byte v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, int, byte)
     */
    @Deprecated
    default Byte apply(Integer t, Integer u, Byte v) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (int) 0, v != null ? v : (byte) 0);
    }
}
