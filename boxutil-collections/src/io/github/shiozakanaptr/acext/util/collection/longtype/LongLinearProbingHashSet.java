package io.github.shiozakanaptr.acext.util.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import io.github.shiozakanaptr.acext.api.collection.HashContainer;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongIterator;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSpliterator;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.LongConsumer;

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
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"UnusedReturnValue", "unused", "NullableProblems", "deprecation", "RedundantCast"})
public class LongLinearProbingHashSet extends AbstractLongSet implements HashContainer<Long>, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static long NULL_SLOT = (long) 0;

    protected transient int threshold = 0;
    protected transient int capacity;
    protected transient int posMask;
    protected int size = 0;
    protected final float loadFactor;
    protected final HashBehavior<Long> hashBehavior;
    protected transient long[] element;

    protected long[] newTable(int cap) {
        return new long[cap];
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
    public LongLinearProbingHashSet(int initialCapacity, float loadFactor, final HashBehavior<Long> hashBehavior, boolean autoShrink) {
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
    public LongLinearProbingHashSet(int initialCapacity, final HashBehavior<Long> hashBehavior) {
        this(initialCapacity, 0.75f, hashBehavior, false);
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     */
    public LongLinearProbingHashSet(int initialCapacity) {
        this(initialCapacity, HashContainer.DEFAULT_LOAD_FACTOR, HashBehaviorFactory.fibonacci(), false);
    }

    public LongLinearProbingHashSet() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public LongLinearProbingHashSet(final Collection<? extends Long> source, float loadFactor, final HashBehavior<Long> hashBehavior) {
        this(Math.max(source.size(), 2), loadFactor, hashBehavior, false);
        this.addAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public LongLinearProbingHashSet(final Collection<? extends Long> source, final HashBehavior<Long> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public LongLinearProbingHashSet(final Collection<? extends Long> source) {
        this(source, HashBehaviorFactory.fibonacci());
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.9f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public LongLinearProbingHashSet(final long[] source, float loadFactor, final HashBehavior<Long> hashBehavior) {
        this(Math.max(source.length, 2), loadFactor, hashBehavior, false);
        this.addAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public LongLinearProbingHashSet(final long[] source, final HashBehavior<Long> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public LongLinearProbingHashSet(final long[] source) {
        this(source, HashBehaviorFactory.fibonacci());
    }

    public void resize(int newCapacity) {
        if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
        final int minSize = InternalCollectionUtil.getHashTableCapacity(this.size + 1, this.getLoadFactor()),
                newTargetCap = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))),
                newCap = Math.max(minSize, newTargetCap);
        if (newCap == this.capacity) return;

        final int newMask = newCap - 1, oldCap;
        final long[] newEle = this.newTable(newCap + 1), oldEle = this.element;

        if (this.size > 0) {
            oldCap = this.capacity;
            for (int i = 0; i < oldCap;) {
                final long currEle;
                if ((currEle = oldEle[i++]) != ((long) NULL_SLOT)) {
                    int pos = this.hashBehavior.hashing(currEle) & newMask;
                    while (newEle[pos] != ((long) NULL_SLOT)) {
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
        this.element[this.capacity] = ((long) NULL_SLOT);
        this.size--;
    }

    protected void removeAndShift(final long[] eleL, int currPos) {
        final int maskL = this.posMask;
        int lastHole = -1;
        long currEle;
        for (int holePos = currPos, nextPos = holePos, dist = 1; (currEle = eleL[nextPos = (nextPos + 1) & maskL]) != ((long) NULL_SLOT); dist++) {
            if (((nextPos - (this.hashBehavior.hashing(currEle) & maskL)) & maskL) >= dist) {
                eleL[holePos] = currEle;
                holePos = lastHole = nextPos;
                dist = 0;
            }
        }
        if (lastHole == -1) lastHole = currPos;
        eleL[lastHole] = ((long) NULL_SLOT);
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

    public boolean contains(long o) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(o, ((long) NULL_SLOT))) return this.withNullEle();

        final int maskL = this.posMask;
        final long[] eleL = this.element;
        long currEle;
        for (int pos = behavior.hashing(o); (currEle = eleL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(o, currEle)) return true;
        }
        return false;
    }

    public boolean add(long e) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(e, ((long) NULL_SLOT))) {
            final boolean result = !this.withNullEle();
            if (result) {
                this.threshold = ~this.threshold;
                this.element[this.capacity] = e;
                this.checkExpand();
            }
            return result;
        }

        final int maskL = this.posMask;
        final long[] eleL = this.element;
        int pos = behavior.hashing(e);
        for (long currEle; (currEle = eleL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(e, currEle)) return false;
        }
        eleL[pos] = e;
        this.checkExpand();
        return true;
    }

    public boolean removeElement(long o) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(o, ((long) NULL_SLOT))) {
            final boolean result = this.withNullEle();
            if (result) {
                this.removeNull();
                this.checkAutoShrink();
            }
            return result;
        }

        final int maskL = this.posMask;
        final long[] eleL = this.element;
        long currEle;
        for (int pos = behavior.hashing(o); (currEle = eleL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(o, currEle)) {
                this.removeAndShift(eleL, pos);
                this.checkAutoShrink();
                return true;
            }
        }
        return false;
    }

    public boolean remapping(long element, LongFunction<? extends Long> remappingFunction) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(element, ((long) NULL_SLOT))) {
            if (!this.withNullEle()) return false;

            final Long newEle = remappingFunction.apply(element);
            if (newEle == null) {
                this.removeNull();
                this.checkAutoShrink();
                return true;
            }
            final long rawEle = newEle;
            return !behavior.equals(rawEle, element) && this.add(rawEle);
        }

        final int maskL = this.posMask;
        final long[] eleL = this.element;
        long currEle;
        for (int pos = behavior.hashing(element); (currEle = eleL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(element, currEle)) {
                final Long newEle = remappingFunction.apply(element);
                final long rawEle = newEle == null ? 0 : newEle;
                if (newEle != null && behavior.equals(rawEle, element)) return false;
                this.removeAndShift(eleL, pos);
                this.checkAutoShrink();
                if (newEle != null) this.add(rawEle);
                return true;
            }
        }
        return false;
    }

    public void swap(Set<Long> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof LongLinearProbingHashSet) {
            final LongLinearProbingHashSet src = (LongLinearProbingHashSet) source;
            if (Objects.equals(src.hashBehavior, this.hashBehavior) && this.getLoadFactor() == src.getThreshold()) {
                final int currCap = this.capacity, srcCap = src.capacity,
                        currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask,
                        currThreshold = this.threshold, srcThreshold = src.threshold;
                final long[] currEle = this.element, srcEle = src.element;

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
            final long[] oldEleL, eleL = Arrays.copyOf(oldEleL = this.element, oldEleL.length);

            this.clear();
            this.addAll(source);
            source.clear();
            for (int pos = 0; pos < capL;) {
                final long currEle;
                if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) {
                    source.add(currEle);
                }
            }

            if (this.withNullEle()) source.add(eleL[capL]);
        }
    }

    public void forEach(LongConsumer action) {
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final long[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final long currEle;
            if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) {
                action.accept(currEle);
            }
        }

        if (this.withNullEle()) action.accept(eleL[capL]);
    }

    public boolean addAll(Collection<? extends Long> c) {
        if (c == this || c.isEmpty()) return false;
        if (c.size() >= this.remaining()) this.reserve(this.size + c.size() + 1);
        if (c instanceof LongLinearProbingHashSet) {
            final LongLinearProbingHashSet cast = (LongLinearProbingHashSet) c;
            boolean result = false;
            final int capL = cast.capacity;
            final long[] eleL = cast.element;
            for (int pos = 0; pos < capL;) {
                final long currEle;
                if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) {
                    result |= this.add(currEle);
                }
            }

            if (cast.withNullEle()) result |= this.add(eleL[capL]);
            return result;
        } else return super.addAll(c);
    }

    public boolean removeIf(LongPredicate filter) {
        if (this.isEmpty()) return false;

        int remaining = this.size;
        final boolean withNullEle = this.withNullEle();
        if (withNullEle) remaining--;
        final int capL = this.capacity;
        final long[] eleL = this.element;
        boolean result = false;
        for (int pos = 0; pos < capL && remaining > 0; pos++) {
            final long currEle;
            if ((currEle = eleL[pos]) != ((long) NULL_SLOT) && filter.test(currEle)) {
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
        return this.removeIf((long l_ele) -> !c.contains(l_ele));
    }

    public boolean isAutoShrink() {
        return this.loadFactor < 0.0f;
    }

    protected boolean withNullEle() {
        return this.threshold < 0;
    }

    protected int getThreshold() {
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

    public HashBehavior<Long> getBehavior() {
        return this.hashBehavior;
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size < 1;
    }

    public LongIterator iterator() {
        return new SetIterator();
    }

    public LongSpliterator spliterator() {
        return new SetSpliterator(0, -1, 0);
    }

    public long[] table() {
        return this.element;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        Arrays.fill(this.element, ((long) NULL_SLOT));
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

    protected long[] prepareArray(final long[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return this.newTable(sizeL);
        if (a.length > sizeL) a[sizeL] = 0;
        return a;
    }

    protected long[] slotToArray(final long[] a) {
        if (this.isEmpty()) return a;

        final int capL = this.capacity();
        final long[] eleL = this.element;
        int idx = 0;
        for (int pos = 0; pos < capL;) {
            final long currEle;
            if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) a[idx++] = currEle;
        }
        if (this.withNullEle()) a[idx] = eleL[capL];
        return a;
    }

    protected <T> T[] prepareArray(final T[] a) {
        final int sizeL = this.withNullEle() ? this.size + 1 : this.size;
        if (a.length < sizeL) return InternalCollectionUtil.newEmptyArray(a, sizeL);
        if (a.length > sizeL) a[sizeL] = null;
        return a;
    }

    protected <T> T[] slotToArray(final T[] a) {
        if (this.isEmpty()) return a;

        final int capL = this.capacity();
        final long[] eleL = this.element;
        int idx = 0;
        for (int pos = 0; pos < capL;) {
            final long currEle;
            if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) a[idx++] = (T) new Long(currEle);
        }
        if (this.withNullEle()) a[idx] = (T) new Long(eleL[capL]);
        return a;
    }

    public long[] toArrayRaw() {
        return this.slotToArray(this.newTable(this.size));
    }

    public long[] toArray(long[] a) {
        return this.slotToArray(this.prepareArray(a));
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
        final long[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final long currEle;
            if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) {
                result += Long.hashCode(currEle);
            }
        }

        if (this.withNullEle()) result += Long.hashCode(eleL[capL]);
        return result;
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof Set<?>) {
            final Set<?> castSet = (Set<?>) o;
            if (castSet.size() != this.size()) return false;
            try {
                if (castSet instanceof LongLinearProbingHashSet) {
                    final LongLinearProbingHashSet cast = (LongLinearProbingHashSet) castSet;
                    if (this.withNullEle() != cast.withNullEle()) return false;
                    final long[] srcEleL = cast.element;

                    final int srcCap = cast.capacity;
                    for (int srcPos = 0; srcPos < srcCap;) {
                        final long srcEle;
                        if ((srcEle = srcEleL[srcPos++]) != ((long) NULL_SLOT)) {
                            if (!this.contains(srcEle)) return false;
                        }
                    }

                    if (this.withNullEle()) return this.element[this.capacity] == srcEleL[srcCap];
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
        final long[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final long currEle;
            if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) {
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append(currEle);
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
        LongLinearProbingHashSet result;
        try {
            result = (LongLinearProbingHashSet) super.clone();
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
        final long[] eleL = this.element;
        for (int pos = 0; pos < capL;) {
            final long currEle;
            if ((currEle = eleL[pos++]) != ((long) NULL_SLOT)) out.writeLong(currEle);
        }

        if (this.withNullEle()) out.writeLong(eleL[capL]);
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        final float checkLoadFactor = this.getLoadFactor();
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehavior);
        InternalCollectionUtil.SerialCheck.ioCheckHashLoadFactor(checkLoadFactor, 0.2f, 0.95f);;
        InternalCollectionUtil.SerialCheck.ioCheckSize(this.size, 0, HashContainer.MAXIMUM_CAPACITY);
        this.capacity = InternalCollectionUtil.SerialCheck.ioGetHashTableCapacity(this.size, checkLoadFactor, HashContainer.MAXIMUM_CAPACITY);
        final int maskL = this.posMask = this.capacity - 1;
        final long[] eleL = this.element = this.newTable(this.capacity + 1);
        this.threshold = 0;

        final HashBehavior<Long> behavior = this.hashBehavior;
        for (int i = this.size; i-- > 0;) {
            final long currEle = in.readLong();
            int pos;
            if (behavior.equals(currEle, ((long) NULL_SLOT))) {
                if (this.withNullEle()) InternalCollectionUtil.SerialCheck.ioCheckElementIsDuplicate(currEle);
                pos = this.capacity;
                this.threshold = ~0;
            } else {
                pos = behavior.hashing(currEle) & maskL;
                long findEle;
                while ((findEle = eleL[pos]) != ((long) NULL_SLOT)) {
                    if (behavior.equals(currEle, findEle)) InternalCollectionUtil.SerialCheck.ioCheckElementIsDuplicate(currEle);
                    pos = (pos + 1) & maskL;
                }
            }
            eleL[pos] = currEle;
        }
        this.calculateThreshold();
    }

    protected class SetIterator implements LongIterator {
        protected int remaining = LongLinearProbingHashSet.this.size;
        protected int posPre = -1;
        protected int pos = -1;

        public boolean hasNext() {
            return this.remaining > 0;
        }

        public long nextLong() {
            final int remainingL;
            if ((remainingL = this.remaining) < 1) throw new NoSuchElementException();

            final long[] eleL = LongLinearProbingHashSet.this.element;
            final int capL = LongLinearProbingHashSet.this.capacity;
            if (remainingL == 1 && LongLinearProbingHashSet.this.withNullEle()) {
                this.remaining = 0;
                return eleL[this.posPre = this.pos = capL];
            }

            for (int i = this.pos + 1; true; i++) {
                if (i >= capL) throw new ConcurrentModificationException();
                if (eleL[i] != ((long) NULL_SLOT)) {
                    this.remaining--;
                    return eleL[this.posPre = this.pos = i];
                }
            }
        }

        public void remove() {
            final int posPreL;
            if ((posPreL = this.posPre) < 0) throw new IllegalStateException();
            if (posPreL == LongLinearProbingHashSet.this.capacity) {
                LongLinearProbingHashSet.this.removeNull();
            } else {
                LongLinearProbingHashSet.this.removeAndShift(LongLinearProbingHashSet.this.element, posPreL);
            }
            this.pos--;
            this.posPre = -1;
        }

        public void forEachRemaining(LongConsumer action) {
            int remainingL;
            if ((remainingL = this.remaining) < 1) return;
            final boolean withNullEle = LongLinearProbingHashSet.this.withNullEle();
            if (withNullEle) remainingL--;
            final long[] eleL = LongLinearProbingHashSet.this.element;
            final int capL = LongLinearProbingHashSet.this.capacity;
            int i, findPre = this.posPre;
            for (i = this.pos + 1; i < capL && remainingL > 0; i++) {
                final long currEle;
                if ((currEle = eleL[i]) != ((long) NULL_SLOT)) {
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

    protected class SetSpliterator implements LongSpliterator {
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
            this.estSize = LongLinearProbingHashSet.this.size;
            return this.limitCap = LongLinearProbingHashSet.this.capacity;
        }

        public LongSpliterator trySplit() {
            final int newLimit = this.getLimitCap(), newIndex = this.index, midIndex = (newIndex + newLimit) >>> 1;
            return newIndex < midIndex ? new SetSpliterator(newIndex, this.index = midIndex, this.estSize >>>= 1) : null;
        }

        public boolean tryAdvance(LongConsumer action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index;
            final long[] eleL = LongLinearProbingHashSet.this.element;
            while (idxL < currLimit) {
                final long currEle;
                if ((currEle = eleL[idxL++]) != ((long) NULL_SLOT)) {
                    this.index = idxL;
                    action.accept(currEle);
                    return true;
                }
            }
            final int capL = LongLinearProbingHashSet.this.capacity;
            if (idxL == currLimit && idxL == capL && LongLinearProbingHashSet.this.withNullEle()) {
                action.accept(eleL[capL]);
                this.index = capL + 1;
                return true;
            }
            this.index = idxL;
            return false;
        }

        public void forEachRemaining(LongConsumer action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index;
            final long[] eleL = LongLinearProbingHashSet.this.element;
            while (idxL < currLimit) {
                final long currEle;
                if ((currEle = eleL[idxL++]) != ((long) NULL_SLOT)) action.accept(currEle);
            }
            final int capL = LongLinearProbingHashSet.this.capacity;
            if (idxL == currLimit && idxL == capL && LongLinearProbingHashSet.this.withNullEle()) {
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
            return (this.limitCap < 0 || this.estSize == LongLinearProbingHashSet.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }
}
