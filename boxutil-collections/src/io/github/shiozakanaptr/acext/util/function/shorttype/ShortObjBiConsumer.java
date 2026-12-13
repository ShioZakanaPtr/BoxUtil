package io.github.shiozakanaptr.acext.util.function.shorttype;

import java.util.function.BiConsumer;

/**
 * Type specialization functional interface.
 *
 * @see BiConsumer
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ShortObjBiConsumer<U> extends BiConsumer<Short, U> {
    void accept(short t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(short, U)
     */
    @Deprecated
    default void accept(Short t, U u) {
        this.accept(t != null ? t : (short) 0, u);
    }
}
