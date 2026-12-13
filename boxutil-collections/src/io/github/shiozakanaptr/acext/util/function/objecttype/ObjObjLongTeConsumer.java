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
public interface ObjObjLongTeConsumer<T, U> extends TeConsumer<T, U, Long> {
    void accept(T t, U u, long v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(T, U, long)
     */
    @Deprecated
    default void accept(T t, U u, Long v) {
        this.accept(t, u, v != null ? v : (long) 0);
    }
}
