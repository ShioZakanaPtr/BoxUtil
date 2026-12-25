package io.github.shiozakanaptr.acext.util.function.objecttype;

import java.util.function.Function;

/**
 * Type specialization functional interface.
 *
 * @see Function
 * @see java.util.function.ToIntFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjToIntFunction<T> extends Function<T, Integer>, java.util.function.ToIntFunction<T> {
    int applyAs(T t);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(T)
     */
    @Deprecated
    default Integer apply(T t) {
        return this.applyAs(t);
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #applyAs(T)
     */
    @Deprecated
    default int applyAsInt(T t) {
        return this.applyAs(t);
    }
}
