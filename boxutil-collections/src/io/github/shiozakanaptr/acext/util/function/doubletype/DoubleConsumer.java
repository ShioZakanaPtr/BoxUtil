package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoubleConsumer extends Consumer<Double> {
    void accept(double t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(double)
     */
    @Deprecated
    default void accept(Double t) {
        this.accept(((Double) t).doubleValue());
    }

    @NotNull
    default DoubleConsumer andThen(@NotNull DoubleConsumer after) {
        Objects.requireNonNull(after);
        return (double t) -> {
            this.accept(t);
            after.accept(t);
        };
    }
}
