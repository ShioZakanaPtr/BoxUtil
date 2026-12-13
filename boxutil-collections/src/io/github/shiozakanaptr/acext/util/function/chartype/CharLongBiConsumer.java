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
public interface CharLongBiConsumer extends BiConsumer<Character, Long> {
    void accept(char t, long u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(char, long)
     */
    @Deprecated
    default void accept(Character t, Long u) {
        this.accept(t != null ? t : (char) 0, u != null ? u : (long) 0);
    }
}
