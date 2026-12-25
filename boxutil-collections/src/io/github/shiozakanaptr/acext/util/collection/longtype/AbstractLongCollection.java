package io.github.shiozakanaptr.acext.util.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongIterator;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSpliterator;

import java.util.*;

public abstract class AbstractLongCollection extends AbstractCollection<Long> implements LongCollection {
    protected AbstractLongCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(long element) {
        LongIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextLong()) return true;
        }
        return false;
    }

    public boolean contains(Object element) {
        if (!(element instanceof Long)) return false;
        return this.contains(((Long) element).longValue());
    }

    public boolean add(long element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(Long element) {
        return this.add(element.longValue());
    }

    public boolean removeElement(long element) {
        LongIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextLong()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeElement(Object element) {
        if (!(element instanceof Long)) return false;
        return this.removeElement(((Long) element).longValue());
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

    public abstract LongIterator iterator();

    public abstract LongSpliterator spliterator();

    public void clear() {
        LongIterator it = this.iterator();
        while (it.hasNext()) {
            it.nextLong();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
