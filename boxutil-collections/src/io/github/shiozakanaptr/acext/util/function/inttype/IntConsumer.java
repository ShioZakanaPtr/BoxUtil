package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntConsumer extends Consumer<Integer> {
    void accept(int t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(int)
     */
    @Deprecated
    default void accept(Integer t) {
        this.accept(((Integer) t).intValue());
    }

    @NotNull
    default IntConsumer andThen(@NotNull IntConsumer after) {
        Objects.requireNonNull(after);
        return (int t) -> {
            this.accept(t);
            after.accept(t);
        };
    }
}
