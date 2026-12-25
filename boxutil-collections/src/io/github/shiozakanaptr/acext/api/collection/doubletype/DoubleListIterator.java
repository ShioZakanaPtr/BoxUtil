package io.github.shiozakanaptr.acext.api.collection.doubletype;

import java.util.ListIterator;

/**
 * Type specialization interface.
 *
 * @see ListIterator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface DoubleListIterator extends ListIterator<Double>, DoubleBidiIterator {
    boolean hasNext();

    int nextIndex();

    double nextDouble();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #nextDouble()
     */
    @Deprecated
    default Double next() {
        return this.nextDouble();
    }

    boolean hasPrevious();

    int previousIndex();

    double previousDouble();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #previousDouble()
     */
    @Deprecated
    default Double previous() {
        return this.previousDouble();
    }

    void remove();

    void set(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #set(double)
     */
    @Deprecated
    default void set(Double element) {
        this.set(element.doubleValue());
    }

    void add(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(double)
     */
    @Deprecated
    default void add(Double element) {
        this.add(element.doubleValue());
    }
}
