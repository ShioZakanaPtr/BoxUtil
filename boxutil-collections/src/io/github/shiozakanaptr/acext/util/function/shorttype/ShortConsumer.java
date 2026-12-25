package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortConsumer extends Consumer<Short> {
    void accept(short t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(short)
     */
    @Deprecated
    default void accept(Short t) {
        this.accept(((Short) t).shortValue());
    }

    @NotNull
    default ShortConsumer andThen(@NotNull ShortConsumer after) {
        Objects.requireNonNull(after);
        return (short t) -> {
            this.accept(t);
            after.accept(t);
        };
    }
}
