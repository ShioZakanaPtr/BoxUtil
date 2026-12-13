package io.github.shiozakanaptr.acext.util.function.longtype;

import java.util.function.BiPredicate;

/**
 * Type specialization functional interface.
 *
 * @see BiPredicate
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface LongCharBiPredicate extends BiPredicate<Long, Character> {
    boolean test(long t, char u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, char)
     */
    @Deprecated
    default boolean test(Long t, Character u) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (char) 0);
    }
}
