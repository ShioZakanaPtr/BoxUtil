package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongConsumer extends Consumer<Long> {
    void accept(long t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(long)
     */
    @Deprecated
    default void accept(Long t) {
        this.accept(((Long) t).longValue());
    }

    @NotNull
    default LongConsumer andThen(@NotNull LongConsumer after) {
        Objects.requireNonNull(after);
        return (long t) -> {
            this.accept(t);
            after.accept(t);
        };
    }
}
