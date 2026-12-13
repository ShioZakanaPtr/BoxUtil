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
public interface ObjObjCharTeConsumer<T, U> extends TeConsumer<T, U, Character> {
    void accept(T t, U u, char v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(T, U, char)
     */
    @Deprecated
    default void accept(T t, U u, Character v) {
        this.accept(t, u, v != null ? v : (char) 0);
    }
}
