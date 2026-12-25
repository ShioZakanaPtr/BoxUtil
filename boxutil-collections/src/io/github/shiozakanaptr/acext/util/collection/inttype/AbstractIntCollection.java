package io.github.shiozakanaptr.acext.util.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.inttype.IntCollection;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntIterator;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntSpliterator;

import java.util.*;

public abstract class AbstractIntCollection extends AbstractCollection<Integer> implements IntCollection {
    protected AbstractIntCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(int element) {
        IntIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextInt()) return true;
        }
        return false;
    }

    public boolean contains(Object element) {
        if (!(element instanceof Integer)) return false;
        return this.contains(((Integer) element).intValue());
    }

    public boolean add(int element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(Integer element) {
        return this.add(element.intValue());
    }

    public boolean removeElement(int element) {
        IntIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextInt()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeElement(Object element) {
        if (!(element instanceof Integer)) return false;
        return this.removeElement(((Integer) element).intValue());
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

    public abstract IntIterator iterator();

    public abstract IntSpliterator spliterator();

    public void clear() {
        IntIterator it = this.iterator();
        while (it.hasNext()) {
            it.nextInt();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
