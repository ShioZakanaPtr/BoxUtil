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
public interface LongFloatBiPredicate extends BiPredicate<Long, Float> {
    boolean test(long t, float u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, float)
     */
    @Deprecated
    default boolean test(Long t, Float u) {
        return this.test(t != null ? t : (long) 0, u != null ? u : (float) 0);
    }
}
