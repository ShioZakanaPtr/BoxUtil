package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.BidiIterator;
import io.github.shiozakanaptr.acext.api.collection.objecttype.*;

import java.util.*;

public abstract class AbstractObjList<E> extends AbstractObjCollection<E> implements ObjList<E> {
    protected AbstractObjList() {}

    public void shrink() {
        this.resize(0);
    }

    public abstract E get(int index);

    public E set(int index, E element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(E element) {
        this.add(this.size(), element);
        return true;
    }

    public void add(int index, E element) {
        throw new UnsupportedOperationException();
    }

    public E removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    public boolean removeElement(Object element) {
        BidiIterator<E> it = this.iterator();
        while (it.hasNext()) {
            if (Objects.equals(element, it.next())) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public int indexOf(Object element) {
        ListIterator<E> it = this.listIterator();
        while (it.hasNext()) {
            if (Objects.equals(element, it.next())) {
                return it.previousIndex();
            }
        }
        return -1;
    }

    public int lastIndexOf(Object element) {
        ListIterator<E> it = this.listIterator(this.size());
        while (it.hasPrevious()) {
            if (Objects.equals(element, it.previous())) {
                return it.nextIndex();
            }
        }
        return -1;
    }

    public abstract BidiIterator<E> iterator();

    public abstract BidiIterator<E> iteratorReversed();

    public abstract Spliterator<E> spliterator();
}
