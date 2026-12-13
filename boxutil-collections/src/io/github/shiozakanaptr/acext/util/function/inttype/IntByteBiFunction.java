package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntByteBiFunction<R> extends BiFunction<Integer, Byte, R> {
    R apply(int t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(int, byte)
     */
    @Deprecated
    default R apply(Integer t, Byte u) {
        return this.apply(t != null ? t : (int) 0, u != null ? u : (byte) 0);
    }
}
