package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;

import java.util.*;

public abstract class AbstractObjCollection<E> extends AbstractCollection<E> implements ObjCollection<E> {
    protected AbstractObjCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(Object element) {
        Iterator<E> it = this.iterator();
        while (it.hasNext()) {
            if (Objects.equals(element, it.next())) return true;
        }
        return false;
    }

    public boolean add(E element) {
        throw new UnsupportedOperationException();
    }

    public boolean removeElement(Object element) {
        Iterator<E> it = this.iterator();
        while (it.hasNext()) {
            if (Objects.equals(element, it.next())) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean remove(Object element) {
        return this.removeElement(element);
    }

    public boolean containsAll(Collection<?> collection) {
        if (collection == this) return true;
        if (this.isEmpty()) return collection.isEmpty();
        return super.containsAll(collection);
    }

    public int capacity() {
        return -1;
    }

    public int remaining() {
        return -1;
    }

    public abstract int size();

    public boolean isEmpty() {
        return this.size() < 1;
    }

    public abstract Iterator<E> iterator();

    public abstract Spliterator<E> spliterator();

    public void clear() {
        Iterator<E> it = this.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
