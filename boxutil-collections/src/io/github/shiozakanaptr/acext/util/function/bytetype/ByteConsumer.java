package io.github.shiozakanaptr.acext.util.function.bytetype;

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
public interface ByteConsumer extends Consumer<Byte> {
    void accept(byte t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #accept(byte)
     */
    @Deprecated
    default void accept(Byte t) {
        this.accept(((Byte) t).byteValue());
    }

    @NotNull
    default ByteConsumer andThen(@NotNull ByteConsumer after) {
        Objects.requireNonNull(after);
        return (byte t) -> {
            this.accept(t);
            after.accept(t);
        };
    }
}
