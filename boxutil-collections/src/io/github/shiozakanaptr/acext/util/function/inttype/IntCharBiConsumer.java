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
public interface IntCharBiConsumer extends BiConsumer<Integer, Character> {
    void accept(int t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(int, char)
     */
    @Deprecated
    default void accept(Integer t, Character u) {
        this.accept(t != null ? t : (int) 0, u != null ? u : (char) 0);
    }
}
