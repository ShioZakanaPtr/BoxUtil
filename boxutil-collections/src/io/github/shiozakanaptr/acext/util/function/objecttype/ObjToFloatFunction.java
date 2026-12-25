package io.github.shiozakanaptr.acext.util.function.objecttype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjToFloatFunction<T> extends Function<T, Float> {
    float applyAs(T t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(T)
     */
    @Deprecated
    default Float apply(T t) {
        return this.applyAs(t);
    }
}
