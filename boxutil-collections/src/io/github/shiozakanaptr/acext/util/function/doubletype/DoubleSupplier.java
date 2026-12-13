package io.github.shiozakanaptr.acext.util.function.doubletype;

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
public interface DoubleSupplier extends Supplier<Double> {
    double getRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Double get() {
        return this.getRaw();
    }
}
