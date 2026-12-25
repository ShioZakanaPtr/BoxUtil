package io.github.shiozakanaptr.acext.util.function.doubletype;

import java.util.function.Supplier;

/**
 * Type specialization functional interface.
 *
 * @see Supplier
 * @see java.util.function.DoubleSupplier
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@FunctionalInterface
public interface DoubleSupplier extends Supplier<Double>, java.util.function.DoubleSupplier {
    double getRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Double get() {
        return this.getRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using uniform naming.
     * @see #getRaw()
     */
    @Deprecated
    default double getAsDouble() {
        return this.getRaw();
    }
}
