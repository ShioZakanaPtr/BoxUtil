package io.github.shiozakanaptr.acext.util.function.inttype;

import java.util.function.Function;

/**
 * Type specialization interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntToFloatFunction extends Function<Integer, Float> {
    float applyAs(int t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Float apply(Integer t) {
        return this.applyAs(((Integer) t).intValue());
    }
}
