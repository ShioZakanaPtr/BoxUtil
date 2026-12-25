package io.github.shiozakanaptr.acext.util.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortCollection;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortIterator;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortSpliterator;

import java.util.*;

public abstract class AbstractShortCollection extends AbstractCollection<Short> implements ShortCollection {
    protected AbstractShortCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(short element) {
        ShortIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextShort()) return true;
        }
        return false;
    }

    public boolean contains(Object element) {
        if (!(element instanceof Short)) return false;
        return this.contains(((Short) element).shortValue());
    }

    public boolean add(short element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(Short element) {
        return this.add(element.shortValue());
    }

    public boolean removeElement(short element) {
        ShortIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextShort()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeElement(Object element) {
        if (!(element instanceof Short)) return false;
        return this.removeElement(((Short) element).shortValue());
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

    public abstract ShortIterator iterator();

    public abstract ShortSpliterator spliterator();

    public void clear() {
        ShortIterator it = this.iterator();
        while (it.hasNext()) {
            it.nextShort();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
