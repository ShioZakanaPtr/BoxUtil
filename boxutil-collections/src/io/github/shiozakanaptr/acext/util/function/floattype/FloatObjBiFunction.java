package io.github.shiozakanaptr.acext.util.function.floattype;

import java.util.function.BiFunction;

/**
 * Type specialization functional interface.
 *
 * @see BiFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface FloatObjBiFunction<U, R> extends BiFunction<Float, U, R> {
    R apply(float t, U u);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(float, U)
     */
    @Deprecated
    default R apply(Float t, U u) {
        return this.apply(t != null ? t : (float) 0, u);
    }
}
