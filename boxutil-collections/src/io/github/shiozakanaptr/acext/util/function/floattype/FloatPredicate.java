package io.github.shiozakanaptr.acext.util.function.floattype;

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
public interface FloatPredicate extends Predicate<Float> {
    boolean test(float t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float)
     */
    @Deprecated
    default boolean test(Float t) {
        return this.test(((Float) t).floatValue());
    }

    @NotNull
    default FloatPredicate and(@NotNull FloatPredicate other) {
        Objects.requireNonNull(other);
        return (float t) -> this.test(t) && other.test(t);
    }

    @NotNull
    default FloatPredicate negate() {
        return (float t) -> !this.test(t);
    }

    @NotNull
    default FloatPredicate or(@NotNull FloatPredicate other) {
        Objects.requireNonNull(other);
        return (float t) -> this.test(t) || other.test(t);
    }
}
