package io.github.shiozakanaptr.acext.util.function.chartype;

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
public interface CharPredicate extends Predicate<Character> {
    boolean test(char t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char)
     */
    @Deprecated
    default boolean test(Character t) {
        return this.test(((Character) t).charValue());
    }

    @NotNull
    default CharPredicate and(@NotNull CharPredicate other) {
        Objects.requireNonNull(other);
        return (char t) -> this.test(t) && other.test(t);
    }

    @NotNull
    default CharPredicate negate() {
        return (char t) -> !this.test(t);
    }

    @NotNull
    default CharPredicate or(@NotNull CharPredicate other) {
        Objects.requireNonNull(other);
        return (char t) -> this.test(t) || other.test(t);
    }
}
