package io.github.shiozakanaptr.acext.util.function.bytetype;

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
public interface ByteSupplier extends Supplier<Byte> {
    byte getRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Byte get() {
        return this.getRaw();
    }
}
