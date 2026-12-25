package io.github.shiozakanaptr.acext.api.collection.chartype;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Type specialization class.
 *
 * @see CharComparator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
final class ReversedCharComparator implements CharComparator, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;

    private final CharComparator comparator;

    public ReversedCharComparator(@NotNull CharComparator comparator) {
        this.comparator = Objects.requireNonNull(comparator);
    }

    public int compare(char objectA, char objectB) {
        return this.comparator.compare(objectA, objectB);
    }

    @NotNull
    public CharComparator reversed() {
        return this.comparator;
    }
}
