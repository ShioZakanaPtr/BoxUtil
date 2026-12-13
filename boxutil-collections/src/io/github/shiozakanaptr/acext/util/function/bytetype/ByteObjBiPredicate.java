package io.github.shiozakanaptr.acext.util.function.bytetype;

import java.util.function.BiPredicate;

/**
 * Type specialization functional interface.
 *
 * @see BiPredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ByteObjBiPredicate<U> extends BiPredicate<Byte, U> {
    boolean test(byte t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte, U)
     */
    @Deprecated
    default boolean test(Byte t, U u) {
        return this.test(t != null ? t : (byte) 0, u);
    }
}
