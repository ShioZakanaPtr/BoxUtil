package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongPredicate extends Predicate<Long> {
    boolean test(long t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long)
     */
    @Deprecated
    default boolean test(Long t) {
        return this.test(((Long) t).longValue());
    }

    @NotNull
    default LongPredicate and(@NotNull LongPredicate other) {
        Objects.requireNonNull(other);
        return (long t) -> this.test(t) && other.test(t);
    }

    @NotNull
    default LongPredicate negate() {
        return (long t) -> !this.test(t);
    }

    @NotNull
    default LongPredicate or(@NotNull LongPredicate other) {
        Objects.requireNonNull(other);
        return (long t) -> this.test(t) || other.test(t);
    }
}
