package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import io.github.shiozakanaptr.acext.api.collection.HashContainer;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.*;

/**
 * A {@link Set} implementation backed by a linear-probing open-addressing hash
 * table.
 *
 * <p>Compared with closed-addressing (separate-chaining) designs, this
 * implementation has lower memory overhead, since entries are stored directly
 * in the table array without per-entry node objects. It also offers a
 * significant speed advantage for primitive element types, where the overhead
 * of boxing and indirection can be avoided.
 *
 * <p>For reference element types such as {@link String}, however, this
 * implementation does not cache hash codes. Depending on the situation, and in
 * particular when lookups are not mostly hits, it might therefore be slower than
 * closed-addressing implementations that cache the hash code once per entry.
 *
 * <p>To avoid unpredictable pauses, this implementation does not shrink
 * automatically when elements are removed by default. If reducing the capacity
 * is necessary, callers must invoke the {@link #shrink()} method explicitly or
 * set {@code autoShrink} to {@code true} at construction time.
 *
 * <p>This class is {@link Cloneable} and {@link Serializable}. The iteration
 * order of its views follows the internal probe sequence and is not guaranteed
 * to be stable across modifications.
 *
 * @param <E> the type of elements maintained by this set
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"unchecked", "UnusedReturnValue", "unused", "NullableProblems", "RedundantCast"})
public class ObjLinearProbingHashSet<E> extends AbstractObjSet<E> implements HashContainer<E>, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static Object NULL_SLOT = null;

    protected transient int threshold = 0;
    protected transient int capacity;
    protected transient int posMask;
    protected int size = 0;
    protected final float loadFactor;
    protected final HashBehavior<E> hashBehavior;
    protected transient E[] element;

    protected E[] newTable(int cap) {
        return (E[]) new Object[cap];
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param autoShrink when {@link #size()} falls below <b>1/4</b> of the current maximum capacity (as derived
     *                   from {@code loadFactor}) and {@link #capacity()} is greater than
     *                   {@link HashContainer#DEFAULT_INITIAL_CAPACITY},
     *                   {@link #shrink()} is called to release memory. However, it was never trigger if removes
     *                   by iterator. Defaults to {@code false}.
     */
    public ObjLinearProbingHashSet(int initialCapacity, float loadFactor, final HashBehavior<E> hashBehavior, boolean autoShrink) {
        this.capacity = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(initialCapacity, 2)));
        this.posMask = this.capacity - 1;
        final float rawLoadFactor = InternalCollectionUtil.checkHashLoadFactor(loadFactor, 0.2f, 0.95f);
        this.loadFactor = autoShrink ? -rawLoadFactor : rawLoadFactor;
        this.hashBehavior = Objects.requireNonNull(hashBehavior);

        this.element = this.newTable(this.capacity + 1);
        this.calculateThreshold();
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLinearProbingHashSet(int initialCapacity, final HashBehavior<E> hashBehavior) {
        this(initialCapacity, 0.75f, hashBehavior, false);
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     */
    public ObjLinearProbingHashSet(int initialCapacity) {
        this(initialCapacity, HashContainer.DEFAULT_LOAD_FACTOR, HashBehaviorFactory.fibonacci(), false);
    }

    public ObjLinearProbingHashSet() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.9f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLinearProbingHashSet(final Collection<? extends E> source, float loadFactor, final HashBehavior<E> hashBehavior) {
        this(Math.max(source.size(), 2), loadFactor, hashBehavior, false);
        this.addAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLinearProbingHashSet(final Collection<? extends E> source, final HashBehavior<E> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public ObjLinearProbingHashSet(final Collection<? extends E> source) {
        this(source, HashBehaviorFactory.fibonacci());
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.9f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public <T extends E> ObjLinearProbingHashSet(final T[] source, float loadFactor, final HashBehavior<E> hashBehavior) {
        this(Math.max(source.length, 2), loadFactor, hashBehavior, false);
        this.addAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public <T extends E> ObjLinearProbingHashSet(final T[] source, final HashBehavior<E> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public <T extends E> ObjLinearProbingHashSet(final T[] source) {
        this(source, HashBehaviorFactory.fibonacci());
    }

    public void resize(int newCapacity) {
        if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
        final int minSize = InternalCollectionUtil.getHashTableCapacity(this.size + 1, this.getLoadFactor()),
                newTargetCap = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))),
                newCap = Math.max(minSize, newTargetCap);
        if (newCap == this.capacity) return;

        final int newMask = newCap - 1, oldCap;
        final E[] newEle = this.newTable(newCap + 1), oldEle = this.element;

        if (this.size > 0) {
            oldCap = this.capacity;
            for (int i = 0; i < oldCap;) {
                final E currEle;
                if ((currEle = oldEle[i++]) != ((E) NULL_SLOT)) {
                    int pos = this.hashBehavior.hashing(currEle) & newMask;
                    while (newEle[pos] != ((E) NULL_SLOT)) {
                        pos = (pos + 1) & newMask;
                    }
                    newEle[pos] = currEle;
                }
            }
            if (this.withNullEle()) newEle[newCap] = oldEle[oldCap];
        }

        this.capacity = newCap;
        this.posMask = newMask;
        this.element = newEle;
        this.calculateThreshold();
    }

    public void reserve(int newMaxSize) {
        if (newMaxSize < 1) throw new IllegalArgumentException("Not a valid size: '" + newMaxSize + '\'');
        final int reqCap = InternalCollectionUtil.getHashTableCapacity(newMaxSize + 1, this.getLoadFactor());
        if (reqCap > this.capacity()) this.resize(reqCap);
    }

    protected void removeNull() {
        this.threshold = ~this.threshold;
        this.element[this.capacity] = ((E) NULL_SLOT);
        this.size--;
    }

    protected void removeAndShift(final E[] eleL, int currPos) {
        final int maskL = this.posMask;
        int lastHole = -1;
        E currEle;
        for (int holePos = currPos, nextPos = holePos, dist = 1; (currEle = eleL[nextPos = (nextPos + 1) & maskL]) != ((E) NULL_SLOT); dist++) {
            if (((nextPos - (this.hashBehavior.hashing(currEle) & maskL)) & maskL) >= dist) {
                eleL[holePos] = currEle;
                holePos = lastHole = nextPos;
                dist = 0;
            }
        }
        if (lastHole == -1) lastHole = currPos;
        eleL[lastHole] = ((E) NULL_SLOT);
        this.size--;
    }

    protected void checkExpand() {
        if (++this.size >= this.getThreshold()) this.resize(InternalCollectionUtil.expandHashArray(this.capacity));
    }

    protected void checkAutoShrink() {
        if (this.isAutoShrink() && this.capacity > HashContainer.DEFAULT_INITIAL_CAPACITY
                && this.size < this.getThreshold() >>> 2) {
            this.shrink();
        }
    }

    public boolean contains(Object o) {
        final HashBehavior<E> behavior = this.hashBehavior;
        if (behavior.equals(o, ((E) NULL_SLOT))) return this.withNullEle();

        final int maskL = this.posMask;
        final E[] eleL = this.element;
        E currEle;
        for (int pos = behavior.hashing(o); (currEle = eleL[pos &= maskL]) != ((E) NULL_SLOT); pos++) {
            if (behavior.equals(o, currEle)) return true;
        }
        return false;
    }

    public boolean add(E e) {
        final HashBehavior<E> behavior = this.hashBehavior;
        if (behavior.equals(e, ((E) NULL_SLOT))) {
            final boolean result = !this.withNullEle();
            if (result) {
                this.threshold = ~this.threshold;
                this.element[this.capacity] = e;
                this.checkExpand();
            }
            return result;
        }

        final int maskL = this.posMask;
        final E[] eleL = this.element;
        int pos = behavior.hashing(e);
        for (E currEle; (currEle = eleL[pos &= maskL]) != ((E) NULL_SLOT); pos++) {
            if (behavior.equals(e, currEle)) return false;
        }
        eleL[pos] = e;
        this.checkExpand();
        return true;
    }

    public boolean removeElement(Object o) {
        final HashBehavior<E> behavior = this.hashBehavior;
        if (behavior.equals(o, ((E) NULL_SLOT))) {
            final boolean result = this.withNullEle();
            if (result) {
                this.removeNull();
                this.checkAutoShrink();
            }
            return result;
        }

        final int maskL = this.posMask;
        final E[] eleL = this.element;
        E currEle;
        for (int pos = behavior.hashing(o); (currEle = eleL[pos &= maskL]) != ((E) NULL_SLOT); pos++) {
            if (behavior.equals(o, currEle)) {
                this.removeAndShift(eleL, pos);
                this.checkAutoShrink();
                return true;
            }
        }
        return false;
    }

    public boolean remapping(E element, Function<? super E, ? extends E> remappingFunction) {
        final HashBehavior<E> behavior = this.hashBehavior;
        if (behavior.equals(element, ((E) NULL_SLOT))) {
            if (!this.withNullEle()) return false;

            final E newEle = remappingFunction.apply(element);
            if (newEle == ((E) NULL_SLOT)) {
                this.removeNull();
                this.checkAutoShrink();
                return true;
            }
            return !behavior.equals(newEle, element) && this.add(newEle);
        }

        final int maskL = this.posMask;
        final E[] eleL = this.element;
        E currEle;
        for (int pos = behavior.hashing(element); (currEle = eleL[pos &= maskL]) != ((E) NULL_SLOT); pos++) {
            if (behavior.equals(element, currEle)) {
                final E newEle = remappingFunction.apply(element);
                if (newEle != null && behavior.equals(newEle, element)) return false;
                this.removeAndShift(eleL, pos);
                this.checkAutoShrink();
                if (newEle != null) this.add(newEle);
                return true;
            }
        }
        return false;
    }

    public void swap(Set<E> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof ObjLinearProbingHashSet<?>) {
            final ObjLinearProbingHashSet<E> src = (ObjLinearProbingHashSet<E>) source;
            if (Objects.equals(src.hashBehavior, this.hashBehavior) && this.getLoadFactor() == src.getLoadFactor()) {
                final int currCap = this.capacity, srcCap = src.capacity,
                        currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask,
                        currThreshold = this.threshold, srcThreshold = src.threshold;
                final E[] currEle = this.element, srcEle = src.element;

                src.capacity = currCap;
                src.size = currSize;
                src.posMask = currMask;
                src.threshold = currThreshold;
                src.element = currEle;
                this.capacity = srcCap;
                this.size = srcSize;
                this.posMask = srcMask;
                this.threshold = srcThreshold;
                this.element = srcEle;
                return;
            }
        }
        if (this.isEmpty()) {
            this.addAll(source);
            source.clear();
        } else {
            final int capL = this.capacity;
            final E[] oldEleL, eleL = Arrays.copyOf(oldEleL = this.element, oldEleL.length);

            this.clear();
            this.addAll(source);
            source.clear();
            for (int pos = 0; pos < capL;) {
                final E currEle;
                if ((currEle = eleL[pos++]) != ((E) NULL_SLOT)) {
                    source.add(currEle);
                }
            }

            if (this.withNullEle()) source.add(eleL[capL]);
        }
    }

    public void forEach(Consumer<? super E> action) {
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final E[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final E currEle;
            if ((currEle = eleL[pos++]) != ((E) NULL_SLOT)) {
                action.accept(currEle);
            }
        }

        if (this.withNullEle()) action.accept(eleL[capL]);
    }

    public boolean addAll(Collection<? extends E> c) {
        if (c == this || c.isEmpty()) return false;
        if (c.size() >= this.remaining()) this.reserve(this.size + c.size() + 1);
        if (c instanceof ObjLinearProbingHashSet) {
            final ObjLinearProbingHashSet<E> cast = (ObjLinearProbingHashSet<E>) c;
            boolean result = false;
            final int capL = cast.capacity;
            final E[] eleL = cast.element;
            for (int pos = 0; pos < capL;) {
                final E currEle;
                if ((currEle = eleL[pos++]) != ((E) NULL_SLOT)) {
                    result |= this.add(currEle);
                }
            }

            if (cast.withNullEle()) result |= this.add(eleL[capL]);
            return result;
        } else return super.addAll(c);
    }

    public boolean removeIf(Predicate<? super E> filter) {
        if (this.isEmpty()) return false;

        int remaining = this.size;
        final boolean withNullEle = this.withNullEle();
        if (withNullEle) remaining--;
        final int capL = this.capacity;
        final E[] eleL = this.element;
        boolean result = false;
        for (int pos = 0; pos < capL && remaining > 0; pos++) {
            final E currEle;
            if ((currEle = eleL[pos]) != ((E) NULL_SLOT) && filter.test(currEle)) {
                remaining--;
                this.removeAndShift(eleL, pos);
                result = true;
            }
        }

        if (withNullEle && filter.test(eleL[capL])) {
            this.removeNull();
            result = true;
        }
        this.checkAutoShrink();
        return result;
    }

    public boolean retainAll(Collection<?> c) {
        return this.removeIf((E l_ele) -> !c.contains(l_ele));
    }

    public boolean isAutoShrink() {
        return this.loadFactor < 0.0f;
    }

    public boolean withNullEle() {
        return this.threshold < 0;
    }

    public int getThreshold() {
        final int result;
        return (result = this.threshold) < 0 ? ~result : result;
    }

    protected void calculateThreshold() {
        final int oldThreshold = this.threshold,
                newThreshold = InternalCollectionUtil.getHashTableThreshold(this.capacity, this.getLoadFactor(), true);
        this.threshold = oldThreshold< 0 ? ~newThreshold : newThreshold;
    }

    public int capacity() {
        return this.capacity;
    }

    public int remaining() {
        return this.getThreshold() - this.size;
    }

    public float getLoadFactor() {
        return Math.abs(this.loadFactor);
    }

    public HashBehavior<E> getBehavior() {
        return this.hashBehavior;
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size < 1;
    }

    public Iterator<E> iterator() {
        return new SetIterator();
    }

    public Spliterator<E> spliterator() {
        return new SetSpliterator(0, -1, 0);
    }

    public E[] table() {
        return this.element;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        Arrays.fill(this.element, ((E) NULL_SLOT));
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final int newCap = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2)));
        if (newCap == this.capacity) {
            this.clear();
        } else {
            this.capacity = newCap;
            this.posMask = newCap - 1;
            this.size = 0;
            this.element = this.newTable(newCap + 1);
            this.calculateThreshold();
        }
    }

    protected <T> T[] prepareArray(final T[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return InternalCollectionUtil.newEmptyArray(a, sizeL);
        if (a.length > sizeL) a[sizeL] = null;
        return a;
    }

    protected <T> T[] slotToArray(final T[] a) {
        if (this.isEmpty()) return a;

        final int capL = this.capacity();
        final E[] eleL = this.element;
        int idx = 0;
        for (int pos = 0; pos < capL;) {
            final E currEle;
            if ((currEle = eleL[pos++]) != ((E) NULL_SLOT)) a[idx++] = (T) currEle;
        }
        if (this.withNullEle()) a[idx] = (T) eleL[capL];
        return a;
    }

    @NotNull
    public Object[] toArray() {
        return this.slotToArray(new Object[this.size]);
    }

    @NotNull
    public <T> T[] toArray(@NotNull T[] a) {
        return this.slotToArray(this.prepareArray(a));
    }

    public int hashCode() {
        if (this.isEmpty()) return 0;

        int result = 0;
        final int capL = this.capacity;
        final E[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final E currEle;
            if ((currEle = eleL[pos++]) != ((E) NULL_SLOT)) {
                result += Objects.hashCode(currEle);
            }
        }

        if (this.withNullEle()) result += Objects.hashCode(eleL[capL]);
        return result;
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof Set<?>) {
            final Set<?> castSet = (Set<?>) o;
            if (castSet.size() != this.size()) return false;
            try {
                if (castSet instanceof ObjLinearProbingHashSet<?>) {
                    final ObjLinearProbingHashSet<?> cast = (ObjLinearProbingHashSet<?>) castSet;
                    if (this.withNullEle() != cast.withNullEle()) return false;
                    final E[] srcEleL = (E[]) cast.element;

                    final int srcCap = cast.capacity;
                    for (int srcPos = 0; srcPos < srcCap;) {
                        final E srcEle;
                        if ((srcEle = srcEleL[srcPos++]) != ((E) NULL_SLOT)) {
                            if (!this.contains(srcEle)) return false;
                        }
                    }

                    if (this.withNullEle()) return Objects.equals(this.element[this.capacity], srcEleL[srcCap]);
                } else {
                    for (final Object e : castSet) {
                        if (!this.contains(e)) return false;
                    }
                }
                return true;
            } catch (ClassCastException | NullPointerException unused) {
                return false;
            }
        }
        return false;
    }

    public String toString() {
        if (this.isEmpty()) return "[]";

        final StringBuilder sb = new StringBuilder();
        sb.append('[');
        final int capL = this.capacity;
        final E[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final E currEle;
            if ((currEle = eleL[pos++]) != ((E) NULL_SLOT)) {
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append(currEle != this ? currEle : "(this Collection)");
            }
        }

        if (this.withNullEle()) {
            if (sb.length() > 1) sb.append(',').append(' ');
            sb.append(eleL[capL]);
        }
        sb.append(']');
        return sb.toString();
    }

    public Object clone() {
        ObjLinearProbingHashSet<E> result;
        try {
            result = (ObjLinearProbingHashSet<E>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        result.element = this.element.clone();
        return result;
    }

    private void writeObject(java.io.ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final E[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final E currEle;
            if ((currEle = eleL[pos++]) != ((E) NULL_SLOT)) out.writeObject(currEle);
        }

        if (this.withNullEle()) out.writeObject(eleL[capL]);
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        final float checkLoadFactor = this.getLoadFactor();
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehavior);
        InternalCollectionUtil.SerialCheck.ioCheckHashLoadFactor(checkLoadFactor, 0.2f, 0.95f);
        InternalCollectionUtil.SerialCheck.ioCheckSize(this.size, 0, HashContainer.MAXIMUM_CAPACITY);
        this.capacity = InternalCollectionUtil.SerialCheck.ioGetHashTableCapacity(this.size, checkLoadFactor, HashContainer.MAXIMUM_CAPACITY);
        final int maskL = this.posMask = this.capacity - 1;
        final E[] eleL = this.element = this.newTable(this.capacity + 1);
        this.threshold = 0;

        final HashBehavior<E> behavior = this.hashBehavior;
        for (int i = this.size; i-- > 0;) {
            final E currEle = (E) in.readObject();
            int pos;
            if (behavior.equals(currEle, ((E) NULL_SLOT))) {
                if (this.withNullEle()) InternalCollectionUtil.SerialCheck.ioCheckElementIsDuplicate(currEle);
                pos = this.capacity;
                this.threshold = ~0;
            } else {
                pos = behavior.hashing(currEle) & maskL;
                E findEle;
                while ((findEle = eleL[pos]) != ((E) NULL_SLOT)) {
                    if (behavior.equals(currEle, findEle)) InternalCollectionUtil.SerialCheck.ioCheckElementIsDuplicate(currEle);
                    pos = (pos + 1) & maskL;
                }
            }
            eleL[pos] = currEle;
        }
        this.calculateThreshold();
    }

    protected class SetIterator implements Iterator<E> {
        protected int remaining = ObjLinearProbingHashSet.this.size;
        protected int posPre = -1;
        protected int pos = -1;

        public boolean hasNext() {
            return this.remaining > 0;
        }

        public E next() {
            final int remainingL;
            if ((remainingL = this.remaining) < 1) throw new NoSuchElementException();

            final E[] eleL = ObjLinearProbingHashSet.this.element;
            final int capL = ObjLinearProbingHashSet.this.capacity;
            if (remainingL == 1 && ObjLinearProbingHashSet.this.withNullEle()) {
                this.remaining = 0;
                return eleL[this.posPre = this.pos = capL];
            }

            for (int i = this.pos + 1; true; i++) {
                if (i >= capL) throw new ConcurrentModificationException();
                if (eleL[i] != ((E) NULL_SLOT)) {
                    this.remaining--;
                    return eleL[this.posPre = this.pos = i];
                }
            }
        }

        public void remove() {
            final int posPreL;
            if ((posPreL = this.posPre) < 0) throw new IllegalStateException();
            if (posPreL == ObjLinearProbingHashSet.this.capacity) {
                ObjLinearProbingHashSet.this.removeNull();
            } else {
                ObjLinearProbingHashSet.this.removeAndShift(ObjLinearProbingHashSet.this.element, posPreL);
            }
            this.pos--;
            this.posPre = -1;
        }

        public void forEachRemaining(Consumer<? super E> action) {
            int remainingL;
            if ((remainingL = this.remaining) < 1) return;
            final boolean withNullEle = ObjLinearProbingHashSet.this.withNullEle();
            if (withNullEle) remainingL--;
            final E[] eleL = ObjLinearProbingHashSet.this.element;
            final int capL = ObjLinearProbingHashSet.this.capacity;
            int i, findPre = this.posPre;
            for (i = this.pos + 1; i < capL && remainingL > 0; i++) {
                final E currEle;
                if ((currEle = eleL[i]) != ((E) NULL_SLOT)) {
                    remainingL--;
                    findPre = i;
                    action.accept(currEle);
                }
            }
            if (withNullEle) {
                findPre = i;
                action.accept(eleL[capL]);
            }
            this.remaining = 0;
            this.posPre = findPre;
            this.pos = capL;
        }
    }

    protected class SetSpliterator implements Spliterator<E> {
        protected int index;
        protected int limitCap;
        protected int estSize;

        protected SetSpliterator(int index, int limitCap, int estSize) {
            this.index = index;
            this.limitCap = limitCap;
            this.estSize = estSize;
        }

        protected int getLimitCap() {
            final int result;
            if ((result = this.limitCap) > -1) return result;
            this.estSize = ObjLinearProbingHashSet.this.size;
            return this.limitCap = ObjLinearProbingHashSet.this.capacity;
        }

        public Spliterator<E> trySplit() {
            final int newLimit = this.getLimitCap(), newIndex = this.index, midIndex = (newIndex + newLimit) >>> 1;
            return newIndex < midIndex ? new SetSpliterator(newIndex, this.index = midIndex, this.estSize >>>= 1) : null;
        }

        public boolean tryAdvance(Consumer<? super E> action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index;
            final E[] eleL = ObjLinearProbingHashSet.this.element;
            while (idxL < currLimit) {
                final E currEle;
                if ((currEle = eleL[idxL++]) != ((E) NULL_SLOT)) {
                    this.index = idxL;
                    action.accept(currEle);
                    return true;
                }
            }
            final int capL = ObjLinearProbingHashSet.this.capacity;
            if (idxL == currLimit && idxL == capL && ObjLinearProbingHashSet.this.withNullEle()) {
                action.accept(eleL[capL]);
                this.index = capL + 1;
                return true;
            }
            this.index = idxL;
            return false;
        }

        public void forEachRemaining(Consumer<? super E> action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index;
            final E[] eleL = ObjLinearProbingHashSet.this.element;
            while (idxL < currLimit) {
                final E currEle;
                if ((currEle = eleL[idxL++]) != ((E) NULL_SLOT)) action.accept(currEle);
            }
            final int capL = ObjLinearProbingHashSet.this.capacity;
            if (idxL == currLimit && idxL == capL && ObjLinearProbingHashSet.this.withNullEle()) {
                action.accept(eleL[capL]);
                idxL = capL + 1;
            }
            this.index = idxL;
        }

        public long estimateSize() {
            this.getLimitCap();
            return this.estSize;
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjLinearProbingHashSet.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT;
        }
    }
}
