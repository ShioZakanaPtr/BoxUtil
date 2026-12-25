package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntPredicate extends Predicate<Integer> {
    boolean test(int t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int)
     */
    @Deprecated
    default boolean test(Integer t) {
        return this.test(((Integer) t).intValue());
    }

    @NotNull
    default IntPredicate and(@NotNull IntPredicate other) {
        Objects.requireNonNull(other);
        return (int t) -> this.test(t) && other.test(t);
    }

    @NotNull
    default IntPredicate negate() {
        return (int t) -> !this.test(t);
    }

    @NotNull
    default IntPredicate or(@NotNull IntPredicate other) {
        Objects.requireNonNull(other);
        return (int t) -> this.test(t) || other.test(t);
    }
}
