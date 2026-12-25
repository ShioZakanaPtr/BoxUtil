package io.github.shiozakanaptr.acext.util.function.inttype;

import java.util.function.Supplier;

/**
 * Type specialization functional interface.
 *
 * @see Supplier
 * @see java.util.function.IntSupplier
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface IntSupplier extends Supplier<Integer>, java.util.function.IntSupplier {
    int getRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Integer get() {
        return this.getRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #getRaw()
     */
    @Deprecated
    default int getAsInt() {
        return this.getRaw();
    }
}
