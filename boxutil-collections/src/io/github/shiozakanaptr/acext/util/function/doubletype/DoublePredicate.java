package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoublePredicate extends Predicate<Double> {
    boolean test(double t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double)
     */
    @Deprecated
    default boolean test(Double t) {
        return this.test(((Double) t).doubleValue());
    }

    @NotNull
    default DoublePredicate and(@NotNull DoublePredicate other) {
        Objects.requireNonNull(other);
        return (double t) -> this.test(t) && other.test(t);
    }

    @NotNull
    default DoublePredicate negate() {
        return (double t) -> !this.test(t);
    }

    @NotNull
    default DoublePredicate or(@NotNull DoublePredicate other) {
        Objects.requireNonNull(other);
        return (double t) -> this.test(t) || other.test(t);
    }
}
