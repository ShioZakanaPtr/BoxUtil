package io.github.shiozakanaptr.acext.util.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.floattype.FloatCollection;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatIterator;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatSpliterator;

import java.util.*;

public abstract class AbstractFloatCollection extends AbstractCollection<Float> implements FloatCollection {
    protected AbstractFloatCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(float element) {
        FloatIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextFloat()) return true;
        }
        return false;
    }

    public boolean contains(Object element) {
        if (!(element instanceof Float)) return false;
        return this.contains(((Float) element).floatValue());
    }

    public boolean add(float element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(Float element) {
        return this.add(element.floatValue());
    }

    public boolean removeElement(float element) {
        FloatIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextFloat()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeElement(Object element) {
        if (!(element instanceof Float)) return false;
        return this.removeElement(((Float) element).floatValue());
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

    public abstract FloatIterator iterator();

    public abstract FloatSpliterator spliterator();

    public void clear() {
        FloatIterator it = this.iterator();
        while (it.hasNext()) {
            it.nextFloat();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
