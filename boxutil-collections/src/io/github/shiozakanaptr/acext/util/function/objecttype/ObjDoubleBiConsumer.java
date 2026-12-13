package io.github.shiozakanaptr.acext.util.function.objecttype;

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
public interface ObjDoubleBiConsumer<T> extends BiConsumer<T, Double> {
    void accept(T t, double u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(T, double)
     */
    @Deprecated
    default void accept(T t, Double u) {
        this.accept(t, u != null ? u : (double) 0);
    }
}
