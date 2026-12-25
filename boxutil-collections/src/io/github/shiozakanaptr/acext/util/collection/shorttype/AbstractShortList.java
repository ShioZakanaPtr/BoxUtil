package io.github.shiozakanaptr.acext.util.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.shorttype.*;

public abstract class AbstractShortList extends AbstractShortCollection implements ShortList {
    protected AbstractShortList() {}

    public void shrink() {
        this.resize(0);
    }

    public abstract short getRaw(int index);

    public short set(int index, short element) {
        throw new UnsupportedOperationException();
    }

    public boolean add(short element) {
        this.add(this.size(), element);
        return true;
    }

    public void add(int index, short element) {
        throw new UnsupportedOperationException();
    }

    public short removeAtRaw(int index) {
        throw new UnsupportedOperationException();
    }

    public boolean removeElement(short element) {
        ShortBidiIterator it = this.iterator();
        while (it.hasNext()) {
            if (element == it.nextShort()) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public int indexOf(short element) {
        ShortListIterator it = this.listIterator();
        while (it.hasNext()) {
            if (element == it.nextShort()) {
                return it.previousIndex();
            }
        }
        return -1;
    }

    public int lastIndexOf(short element) {
        ShortListIterator it = this.listIterator(this.size());
        while (it.hasPrevious()) {
            if (element == it.previousShort()) {
                return it.nextIndex();
            }
        }
        return -1;
    }

    public abstract ShortBidiIterator iterator();

    public abstract ShortBidiIterator iteratorReversed();

    public abstract ShortSpliterator spliterator();
}
