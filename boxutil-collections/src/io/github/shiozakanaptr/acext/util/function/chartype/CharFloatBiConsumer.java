package io.github.shiozakanaptr.acext.util.function.chartype;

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
public interface CharFloatBiConsumer extends BiConsumer<Character, Float> {
    void accept(char t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(char, float)
     */
    @Deprecated
    default void accept(Character t, Float u) {
        this.accept(t != null ? t : (char) 0, u != null ? u : (float) 0);
    }
}
