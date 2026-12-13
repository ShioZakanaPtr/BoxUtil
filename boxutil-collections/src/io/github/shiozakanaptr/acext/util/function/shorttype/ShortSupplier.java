package io.github.shiozakanaptr.acext.util.function.shorttype;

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
public interface ShortSupplier extends Supplier<Short> {
    short getRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Short get() {
        return this.getRaw();
    }
}
