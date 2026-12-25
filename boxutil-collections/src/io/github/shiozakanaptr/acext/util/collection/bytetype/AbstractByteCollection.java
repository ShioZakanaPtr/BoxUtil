package io.github.shiozakanaptr.acext.util.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteCollection;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteIterator;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteSpliterator;

import java.util.*;

public abstract class AbstractByteCollection extends AbstractCollection<Byte> implements ByteCollection {
    protected AbstractByteCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(byte element) {
        ByteIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextByte()) return true;
        }
        return false;
    }

    public boolean contains(Object element) {
        if (!(element instanceof Byte)) return false;
        return this.contains(((Byte) element).byteValue());
    }

    public boolean add(byte element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(Byte element) {
        return this.add(element.byteValue());
    }

    public boolean removeElement(byte element) {
        ByteIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextByte()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeElement(Object element) {
        if (!(element instanceof Byte)) return false;
        return this.removeElement(((Byte) element).byteValue());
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

    public abstract ByteIterator iterator();

    public abstract ByteSpliterator spliterator();

    public void clear() {
        ByteIterator it = this.iterator();
        while (it.hasNext()) {
            it.nextByte();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
