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
public interface LongObjBiPredicate<U> extends BiPredicate<Long, U> {
    boolean test(long t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long, U)
     */
    @Deprecated
    default boolean test(Long t, U u) {
        return this.test(t != null ? t : (long) 0, u);
    }
}
