package io.github.shiozakanaptr.acext.util.collection.doubletype;

import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleCollection;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleIterator;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleSpliterator;

import java.util.*;

public abstract class AbstractDoubleCollection extends AbstractCollection<Double> implements DoubleCollection {
    protected AbstractDoubleCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(double element) {
        DoubleIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextDouble()) return true;
        }
        return false;
    }

    public boolean contains(Object element) {
        if (!(element instanceof Double)) return false;
        return this.contains(((Double) element).doubleValue());
    }

    public boolean add(double element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(Double element) {
        return this.add(element.doubleValue());
    }

    public boolean removeElement(double element) {
        DoubleIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextDouble()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeElement(Object element) {
        if (!(element instanceof Double)) return false;
        return this.removeElement(((Double) element).doubleValue());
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

    public abstract DoubleIterator iterator();

    public abstract DoubleSpliterator spliterator();

    public void clear() {
        DoubleIterator it = this.iterator();
        while (it.hasNext()) {
            it.nextDouble();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
