package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongLongCharTeOperator extends TeFunction<Long, Long, Character, Character> {
    char apply(long t, long u, char v);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(long, long, char)
     */
    @Deprecated
    default Character apply(Long t, Long u, Character v) {
        return this.apply(t != null ? t : (long) 0, u != null ? u : (long) 0, v != null ? v : (char) 0);
    }
}
