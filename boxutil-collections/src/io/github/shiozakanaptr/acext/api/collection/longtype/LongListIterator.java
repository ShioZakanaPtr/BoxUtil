package io.github.shiozakanaptr.acext.api.collection.longtype;

import java.util.ListIterator;

/**
 * Type specialization interface.
 *
 * @see ListIterator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface LongListIterator extends ListIterator<Long>, LongBidiIterator {
    boolean hasNext();

    int nextIndex();

    long nextLong();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #nextLong()
     */
    @Deprecated
    default Long next() {
        return this.nextLong();
    }

    boolean hasPrevious();

    int previousIndex();

    long previousLong();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #previousLong()
     */
    @Deprecated
    default Long previous() {
        return this.previousLong();
    }

    void remove();

    void set(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #set(long)
     */
    @Deprecated
    default void set(Long element) {
        this.set(element.longValue());
    }

    void add(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(long)
     */
    @Deprecated
    default void add(Long element) {
        this.add(element.longValue());
    }
}
