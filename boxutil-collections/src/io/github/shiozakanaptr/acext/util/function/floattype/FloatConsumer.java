package io.github.shiozakanaptr.acext.util.function.floattype;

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
public interface FloatConsumer extends Consumer<Float> {
    void accept(float t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(float)
     */
    @Deprecated
    default void accept(Float t) {
        this.accept(((Float) t).floatValue());
    }

    @NotNull
    default FloatConsumer andThen(@NotNull FloatConsumer after) {
        Objects.requireNonNull(after);
        return (float t) -> {
            this.accept(t);
            after.accept(t);
        };
    }
}
