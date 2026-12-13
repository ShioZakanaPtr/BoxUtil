package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortObjBiPredicate<U> extends BiPredicate<Short, U> {
    boolean test(short t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, U)
     */
    @Deprecated
    default boolean test(Short t, U u) {
        return this.test(t != null ? t : (short) 0, u);
    }
}
