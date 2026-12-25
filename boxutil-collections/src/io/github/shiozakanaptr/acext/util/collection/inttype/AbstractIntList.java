package io.github.shiozakanaptr.acext.util.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.inttype.*;

public abstract class AbstractIntList extends AbstractIntCollection implements IntList {
    protected AbstractIntList() {}

    public void shrink() {
        this.resize(0);
    }

    public abstract int getRaw(int index);

    public int set(int index, int element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(int element) {
        this.add(this.size(), element);
        return true;
    }

    public void add(int index, int element) {
        throw new UnsupportedOperationException();
    }

    public int removeAtRaw(int index) {
        throw new UnsupportedOperationException();
    }

    public boolean removeElement(int element) {
        IntBidiIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextInt()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public int indexOf(int element) {
        IntListIterator it = this.listIterator();
        while (it.hasNext()) {
            if (element == it.nextInt()) {
                return it.previousIndex();
            }
        }
        return -1;
    }

    public int lastIndexOf(int element) {
        IntListIterator it = this.listIterator(this.size());
        while (it.hasPrevious()) {
            if (element == it.previousInt()) {
                return it.nextIndex();
            }
        }
        return -1;
    }

    public abstract IntBidiIterator iterator();

    public abstract IntBidiIterator iteratorReversed();

    public abstract IntSpliterator spliterator();
}
