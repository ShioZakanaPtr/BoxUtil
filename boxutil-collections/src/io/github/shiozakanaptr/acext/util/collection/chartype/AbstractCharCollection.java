package io.github.shiozakanaptr.acext.util.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.chartype.CharCollection;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharIterator;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharSpliterator;

import java.util.*;

public abstract class AbstractCharCollection extends AbstractCollection<Character> implements CharCollection {
    protected AbstractCharCollection() {}

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException();
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException();
    }

    public boolean contains(char element) {
        CharIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextChar()) return true;
        }
        return false;
    }

    public boolean contains(Object element) {
        if (!(element instanceof Character)) return false;
        return this.contains(((Character) element).charValue());
    }

    public boolean add(char element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(Character element) {
        return this.add(element.charValue());
    }

    public boolean removeElement(char element) {
        CharIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextChar()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public boolean removeElement(Object element) {
        if (!(element instanceof Character)) return false;
        return this.removeElement(((Character) element).charValue());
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

    public abstract CharIterator iterator();

    public abstract CharSpliterator spliterator();

    public void clear() {
        CharIterator it = this.iterator();
        while (it.hasNext()) {
            it.nextChar();
            it.remove();
        }
    }

    public void clear(int newCapacity) {
        this.clear();
        this.resize(newCapacity);
    }
}
