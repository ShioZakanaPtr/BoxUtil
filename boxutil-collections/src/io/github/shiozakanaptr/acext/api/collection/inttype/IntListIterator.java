package io.github.shiozakanaptr.acext.api.collection.inttype;

import java.util.ListIterator;

/**
 * Type specialization interface.
 *
 * @see ListIterator
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface IntListIterator extends ListIterator<Integer>, IntBidiIterator {
    boolean hasNext();

    int nextIndex();

    int nextInt();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #nextInt()
     */
    @Deprecated
    default Integer next() {
        return this.nextInt();
    }

    boolean hasPrevious();

    int previousIndex();

    int previousInt();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #previousInt()
     */
    @Deprecated
    default Integer previous() {
        return this.previousInt();
    }

    void remove();

    void set(int element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #set(int)
     */
    @Deprecated
    default void set(Integer element) {
        this.set(element.intValue());
    }

    void add(int element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(int)
     */
    @Deprecated
    default void add(Integer element) {
        this.add(element.intValue());
    }
}
