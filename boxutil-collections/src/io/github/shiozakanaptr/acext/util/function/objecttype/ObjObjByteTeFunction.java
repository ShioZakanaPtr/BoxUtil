package io.github.shiozakanaptr.acext.util.function.objecttype;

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
public interface ObjObjByteTeFunction<T, U, R> extends TeFunction<T, U, Byte, R> {
    R apply(T t, U u, byte v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T, U, byte)
     */
    @Deprecated
    default R apply(T t, U u, Byte v) {
        return this.apply(t, u, v != null ? v : (byte) 0);
    }
}
