package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.objecttype.*;

import java.util.*;
import java.util.function.Function;

public abstract class AbstractObjSet<E> extends AbstractObjCollection<E> implements ObjSet<E> {
    protected AbstractObjSet() {}

    public boolean remapping(E element, Function<? super E, ? extends E> remappingFunction) {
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
                return this.removeIf((E element) -> collection.contains(element));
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

    public abstract Iterator<E> iterator();

    public abstract Spliterator<E> spliterator();

    public int hashCode() {
        int result = 0;
        Iterator<E> it = this.iterator();
        while (it.hasNext()) {
            final E nextObj = it.next();
            if (nextObj != null) result += Objects.hashCode(nextObj);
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
