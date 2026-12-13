package io.github.shiozakanaptr.acext.util.function.longtype;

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
public interface LongSupplier extends Supplier<Long> {
    long getRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Long get() {
        return this.getRaw();
    }
}
