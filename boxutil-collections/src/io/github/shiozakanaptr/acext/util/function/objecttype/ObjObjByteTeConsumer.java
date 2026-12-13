package io.github.shiozakanaptr.acext.util.function.objecttype;

import io.github.shiozakanaptr.acext.util.function.TeConsumer;

/**
 * Type specialization functional interface.
 *
 * @see TeConsumer
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjObjByteTeConsumer<T, U> extends TeConsumer<T, U, Byte> {
    void accept(T t, U u, byte v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(T, U, byte)
     */
    @Deprecated
    default void accept(T t, U u, Byte v) {
        this.accept(t, u, v != null ? v : (byte) 0);
    }
}
