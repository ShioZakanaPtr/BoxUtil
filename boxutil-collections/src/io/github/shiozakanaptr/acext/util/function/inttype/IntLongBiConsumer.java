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
public interface IntLongBiConsumer extends BiConsumer<Integer, Long> {
    void accept(int t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(int, long)
     */
    @Deprecated
    default void accept(Integer t, Long u) {
        this.accept(t != null ? t : (int) 0, u != null ? u : (long) 0);
    }
}
