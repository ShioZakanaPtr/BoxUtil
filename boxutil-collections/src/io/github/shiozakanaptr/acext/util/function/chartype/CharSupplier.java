package io.github.shiozakanaptr.acext.util.function.chartype;

import java.util.function.Supplier;

/**
 * Type specialization functional interface.
 *
 * @see Supplier
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface CharSupplier extends Supplier<Character> {
    char getRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Character get() {
        return this.getRaw();
    }
}
