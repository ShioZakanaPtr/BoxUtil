package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortPredicate extends Predicate<Short> {
    boolean test(short t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short)
     */
    @Deprecated
    default boolean test(Short t) {
        return this.test(((Short) t).shortValue());
    }

    @NotNull
    default ShortPredicate and(@NotNull ShortPredicate other) {
        Objects.requireNonNull(other);
        return (short t) -> this.test(t) && other.test(t);
    }

    @NotNull
    default ShortPredicate negate() {
        return (short t) -> !this.test(t);
    }

    @NotNull
    default ShortPredicate or(@NotNull ShortPredicate other) {
        Objects.requireNonNull(other);
        return (short t) -> this.test(t) || other.test(t);
    }
}
