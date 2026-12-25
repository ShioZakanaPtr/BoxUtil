package io.github.shiozakanaptr.acext.util.function.chartype;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Type specialization functional interface.
 *
 * @see Consumer
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharConsumer extends Consumer<Character> {
    void accept(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(char)
     */
    @Deprecated
    default void accept(Character t) {
        this.accept(((Character) t).charValue());
    }

    @NotNull
    default CharConsumer andThen(@NotNull CharConsumer after) {
        Objects.requireNonNull(after);
        return (char t) -> {
            this.accept(t);
            after.accept(t);
        };
    }
}
