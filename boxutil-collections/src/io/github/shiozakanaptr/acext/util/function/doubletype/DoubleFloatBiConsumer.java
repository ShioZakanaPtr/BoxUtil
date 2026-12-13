package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoubleFloatBiConsumer extends BiConsumer<Double, Float> {
    void accept(double t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(double, float)
     */
    @Deprecated
    default void accept(Double t, Float u) {
        this.accept(t != null ? t : (double) 0, u != null ? u : (float) 0);
    }
}
