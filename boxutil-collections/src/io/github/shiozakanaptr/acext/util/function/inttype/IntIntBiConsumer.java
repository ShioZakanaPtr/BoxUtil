package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntIntBiConsumer extends BiConsumer<Integer, Integer> {
    void accept(int t, int u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(int, int)
     */
    @Deprecated
    default void accept(Integer t, Integer u) {
        this.accept(t != null ? t : (int) 0, u != null ? u : (int) 0);
    }
}
