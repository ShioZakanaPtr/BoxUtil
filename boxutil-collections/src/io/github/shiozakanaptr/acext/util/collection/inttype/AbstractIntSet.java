package io.github.shiozakanaptr.acext.util.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.inttype.*;
import io.github.shiozakanaptr.acext.util.function.inttype.IntFunction;

import java.util.*;

public abstract class AbstractIntSet extends AbstractIntCollection implements IntSet {
    protected AbstractIntSet() {}

    public boolean remapping(int element, IntFunction<? extends Integer> remappingFunction) {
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
                return this.removeIf((Integer element) -> collection.contains(element));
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

    public abstract IntIterator iterator();

    public abstract IntSpliterator spliterator();

    public int hashCode() {
        int result = 0;
        IntIterator it = this.iterator();
        while (it.hasNext()) {
            result += Integer.hashCode(it.nextInt());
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
