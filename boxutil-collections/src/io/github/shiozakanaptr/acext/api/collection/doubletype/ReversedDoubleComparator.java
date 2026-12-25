package io.github.shiozakanaptr.acext.api.collection.doubletype;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Type specialization class.
 *
 * @see DoubleComparator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
final class ReversedDoubleComparator implements DoubleComparator, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;

    private final DoubleComparator comparator;

    public ReversedDoubleComparator(@NotNull DoubleComparator comparator) {
        this.comparator = Objects.requireNonNull(comparator);
    }

    public int compare(double objectA, double objectB) {
        return this.comparator.compare(objectA, objectB);
    }

    @NotNull
    public DoubleComparator reversed() {
        return this.comparator;
    }
}
