package io.github.shiozakanaptr.acext.api.collection.bytetype;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Type specialization class.
 *
 * @see ByteComparator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
final class ReversedByteComparator implements ByteComparator, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;

    private final ByteComparator comparator;

    public ReversedByteComparator(@NotNull ByteComparator comparator) {
        this.comparator = Objects.requireNonNull(comparator);
    }

    public int compare(byte objectA, byte objectB) {
        return this.comparator.compare(objectA, objectB);
    }

    @NotNull
    public ByteComparator reversed() {
        return this.comparator;
    }
}
