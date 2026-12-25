package io.github.shiozakanaptr.acext.util.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.shorttype.*;
import io.github.shiozakanaptr.acext.util.function.shorttype.ShortFunction;

import java.util.*;

public abstract class AbstractShortSet extends AbstractShortCollection implements ShortSet {
    protected AbstractShortSet() {}

    public boolean remapping(short element, ShortFunction<? extends Short> remappingFunction) {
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
                return this.removeIf((Short element) -> collection.contains(element));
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

    public abstract ShortIterator iterator();

    public abstract ShortSpliterator spliterator();

    public int hashCode() {
        int result = 0;
        ShortIterator it = this.iterator();
        while (it.hasNext()) {
            result += Short.hashCode(it.nextShort());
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
