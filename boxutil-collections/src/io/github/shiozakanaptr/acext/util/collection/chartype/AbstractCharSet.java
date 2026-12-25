package io.github.shiozakanaptr.acext.util.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.chartype.*;
import io.github.shiozakanaptr.acext.util.function.chartype.CharFunction;

import java.util.*;

public abstract class AbstractCharSet extends AbstractCharCollection implements CharSet {
    protected AbstractCharSet() {}

    public boolean remapping(char element, CharFunction<? extends Character> remappingFunction) {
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
                return this.removeIf((Character element) -> collection.contains(element));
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

    public abstract CharIterator iterator();

    public abstract CharSpliterator spliterator();

    public int hashCode() {
        int result = 0;
        CharIterator it = this.iterator();
        while (it.hasNext()) {
            result += Character.hashCode(it.nextChar());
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
