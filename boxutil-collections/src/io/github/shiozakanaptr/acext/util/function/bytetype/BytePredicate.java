package io.github.shiozakanaptr.acext.util.function.bytetype;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Type specialization functional interface.
 *
 * @see Predicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface BytePredicate extends Predicate<Byte> {
    boolean test(byte t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte)
     */
    @Deprecated
    default boolean test(Byte t) {
        return this.test(((Byte) t).byteValue());
    }

    @NotNull
    default BytePredicate and(@NotNull BytePredicate other) {
        Objects.requireNonNull(other);
        return (byte t) -> this.test(t) && other.test(t);
    }

    @NotNull
    default BytePredicate negate() {
        return (byte t) -> !this.test(t);
    }

    @NotNull
    default BytePredicate or(@NotNull BytePredicate other) {
        Objects.requireNonNull(other);
        return (byte t) -> this.test(t) || other.test(t);
    }
}
