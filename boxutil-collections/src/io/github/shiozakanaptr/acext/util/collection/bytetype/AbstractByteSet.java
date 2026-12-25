package io.github.shiozakanaptr.acext.util.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.bytetype.*;
import io.github.shiozakanaptr.acext.util.function.bytetype.ByteFunction;

import java.util.*;

public abstract class AbstractByteSet extends AbstractByteCollection implements ByteSet {
    protected AbstractByteSet() {}

    public boolean remapping(byte element, ByteFunction<? extends Byte> remappingFunction) {
        throw new UnsupportedOperationException();
    }

    public boolean removeAll(Collection<?> collection) {
        if (this.isEmpty()) return false;

        if (collection instanceof List<?>) {
            boolean result = false;
            for (Object element : collection) {
                result |= this.remove(element);
            }
            return result;
        } else {
            if (this.size() > collection.size()) {
                boolean result = false;
                for (Object element : collection) {
                    result |= this.remove(element);
                }
                return result;
            } else {
                return this.removeIf((Byte element) -> collection.contains(element));
            }
        }
    }

    public boolean containsAll(Collection<?> collection) {
        if (collection == this) return true;
        if (this.isEmpty()) return collection.isEmpty();
        if (collection instanceof Set<?> && this.size() < collection.size()) return false;

        for (Object element : collection) {
            if (!this.contains(element)) return false;
        }
        return true;
    }

    public abstract ByteIterator iterator();

    public abstract ByteSpliterator spliterator();

    public int hashCode() {
        int result = 0;
        ByteIterator it = this.iterator();
        while (it.hasNext()) {
            result += Byte.hashCode(it.nextByte());
        }
        return result;
    }

    public boolean equals(Object object) {
        if (object == this) return true;

        if (object instanceof Set<?>) {
            Set<?> cast = (Set<?>) object;
            if (cast.size() != this.size()) return false;
            try {
                return this.containsAll(cast);
            } catch (ClassCastException | NullPointerException unused) {
                return false;
            }
        }
        return false;
    }
}
