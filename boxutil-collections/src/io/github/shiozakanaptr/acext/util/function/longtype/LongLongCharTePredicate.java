package io.github.shiozakanaptr.acext.util.function.longtype;

import io.github.shiozakanaptr.acext.util.function.TePredicate;

/**
 * Type specialization functional interface.
 *
 * @see TePredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongLongCharTePredicate extends TePredicate<Long, Long, Character> {
    boolean test(long t, long u, char v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, long, char)
     */
    @Deprecated
    default boolean test(Long t, Long u, Character v) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (char) 0);
    }
}
