package io.github.shiozakanaptr.acext.util.function.inttype;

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
public interface IntObjBiPredicate<U> extends BiPredicate<Integer, U> {
    boolean test(int t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int, U)
     */
    @Deprecated
    default boolean test(Integer t, U u) {
        return this.test(t != null ? t : (int) 0, u);
    }
}
