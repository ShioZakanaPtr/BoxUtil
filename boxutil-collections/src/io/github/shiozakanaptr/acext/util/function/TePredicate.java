package io.github.shiozakanaptr.acext.util.function;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a predicate (boolean-valued function) of three arguments.
 * This is the three-arity specialization of
 * {@link java.util.function.Predicate}.
 *
 * <p>This is a <a href="{@docRoot}/java.base/java/lang/FunctionalInterface.html">functional interface</a>
 * whose functional method is {@link #test(Object, Object, Object)}.
 *
 * @param <T> the type of the first argument to the predicate
 * @param <U> the type of the second argument to the predicate
 * @param <V> the type of the third argument to the predicate
 *
 * @see java.util.function.Predicate
 * @see java.util.function.BiPredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface TePredicate<T, U, V> extends TeFunction<T, U, V, Boolean> {
    /**
     * Evaluates this predicate on the given arguments.
     *
     * @param t the first input argument
     * @param u the second input argument
     * @param v the third input argument
     * @return {@code true} if the input arguments match the predicate,
     *         otherwise {@code false}
     */
    boolean test(T t, U u, V v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(T, U, V)
     */
    @Deprecated
    default Boolean apply(T t, U u, V v) {
        return this.test(t, u, v);
    }

    /**
     * Returns a composed predicate that represents a short-circuiting logical
     * AND of this predicate and another. When evaluating the composed
     * predicate, if this predicate is {@code false}, then the {@code other}
     * predicate is not evaluated.
     *
     * <p>Any exceptions thrown during evaluation of either predicate are relayed
     * to the caller; if evaluation of this predicate throws an exception, the
     * {@code other} predicate will not be evaluated.
     *
     * @param other a predicate that will be logically-ANDed with this
     *              predicate
     * @return a composed predicate that represents the short-circuiting logical
     *         AND of this predicate and the {@code other} predicate
     * @throws NullPointerException if {@code other} is {@code null}
     */
    default TePredicate<T, U, V> and(@NotNull TePredicate<? super T, ? super U, ? super V> other) {
        return (T t, U u, V v) -> test(t, u, v) && other.test(t, u, v);
    }

    /**
     * Returns a predicate that represents the logical negation of this
     * predicate.
     *
     * @return a predicate that represents the logical negation of this
     *         predicate
     */
    default TePredicate<T, U, V> negate() {
        return (T t, U u, V v) -> !test(t, u, v);
    }

    /**
     * Returns a composed predicate that represents a short-circuiting logical
     * OR of this predicate and another. When evaluating the composed
     * predicate, if this predicate is {@code true}, then the {@code other}
     * predicate is not evaluated.
     *
     * <p>Any exceptions thrown during evaluation of either predicate are relayed
     * to the caller; if evaluation of this predicate throws an exception, the
     * {@code other} predicate will not be evaluated.
     *
     * @param other a predicate that will be logically-ORed with this
     *              predicate
     * @return a composed predicate that represents the short-circuiting logical
     *         OR of this predicate and the {@code other} predicate
     * @throws NullPointerException if {@code other} is {@code null}
     */
    default TePredicate<T, U, V> or(@NotNull TePredicate<? super T, ? super U, ? super V> other) {
        return (T t, U u, V v) -> test(t, u, v) || other.test(t, u, v);
    }
}
