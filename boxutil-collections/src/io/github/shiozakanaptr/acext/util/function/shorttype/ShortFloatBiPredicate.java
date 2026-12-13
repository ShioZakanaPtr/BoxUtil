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
public interface ShortFloatBiPredicate extends BiPredicate<Short, Float> {
    boolean test(short t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short, float)
     */
    @Deprecated
    default boolean test(Short t, Float u) {
        return this.test(t != null ? t : (short) 0, u != null ? u : (float) 0);
    }
}
