package io.github.shiozakanaptr.acext.util.function.objecttype;

import io.github.shiozakanaptr.acext.util.function.TeFunction;

/**
 * Type specialization functional interface.
 *
 * @see TeFunction
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface ObjObjCharTeOperator<T, U> extends TeFunction<T, U, Character, Character> {
    char apply(T t, U u, char v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(T, U, char)
     */
    @Deprecated
    default Character apply(T t, U u, Character v) {
        return this.apply(t, u, v != null ? v : (char) 0);
    }
}
