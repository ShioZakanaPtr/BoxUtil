package io.github.shiozakanaptr.acext.util.function.objecttype;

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
public interface ObjByteBiPredicate<T> extends BiPredicate<T, Byte> {
    boolean test(T t, byte u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, byte)
     */
    @Deprecated
    default boolean test(T t, Byte u) {
        return this.test(t, u != null ? u : (byte) 0);
    }
}
