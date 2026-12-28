package io.github.shiozakanaptr.acext.util.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import io.github.shiozakanaptr.acext.api.collection.HashContainer;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongIterator;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongObjMap;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSet;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSpliterator;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.collection.objecttype.AbstractObjCollection;
import io.github.shiozakanaptr.acext.util.collection.objecttype.AbstractObjSet;
import io.github.shiozakanaptr.acext.util.function.inttype.IntFunction;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.longtype.LongFunction;
import io.github.shiozakanaptr.acext.util.function.longtype.LongPredicate;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.*;
import java.util.function.LongConsumer;

/**
 * A {@link Map} implementation backed by a linear-probing open-addressing
 * hash table.
 *
 * <p>Compared with closed-addressing (separate-chaining) designs, this
 * implementation has lower memory overhead, since entries are stored directly
 * in the table array without per-entry node objects. It also offers a
 * significant speed advantage for primitive key and value types, where the
 * overhead of boxing and indirection can be avoided.
 *
 * <p>For reference types such as {@link String}, however, this implementation
 * does not cache hash codes. Depending on the situation, and in particular when
 * lookups are not mostly hits, it might therefore be slower than
 * closed-addressing implementations that cache the hash code once per entry.
 *
 * <p>To avoid unpredictable pauses, this implementation does not shrink
 * automatically when elements are removed by default. If reducing the capacity
 * is necessary, callers must invoke the {@link #shrink()} method explicitly or
 * set {@code autoShrink} to {@code true} at construction time.
 *
 * <p>The collections returned by view methods such as {@link #keySet()},
 * {@link #values()} and {@link #entrySet()} are not cached in dedicated fields,
 * so every call creates and returns a new object. Callers that depend on these
 * methods must cache the returned collection themselves to avoid allocating a
 * large number of short-lived objects across repeated calls.
 *
 * <p>This class is {@link Cloneable} and {@link Serializable}. The iteration
 * order of its views follows the internal probe sequence and is not guaranteed
 * to be stable across modifications.
 *
 * @param <V> the type of mapped values
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"unchecked", "UnusedReturnValue", "unused", "NullableProblems", "deprecation", "RedundantCast"})
public class LongObjLinearProbingHashMap<V> implements LongObjMap<V>, HashContainer<Long>, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static long NULL_SLOT = (long) 0;

    protected transient int capacity;
    protected transient int posMask;
    protected int size = 0;
    protected final float loadFactor;
    protected transient int threshold = 0;
    protected V defVal = null;
    protected final HashBehavior<Long> hashBehavior;
    protected transient long[] keyTable;
    protected transient V[] valueTable;

    protected long[] newKeyTable(int cap) {
        return new long[cap];
    }

    protected V[] newValueTable(int cap) {
        return (V[]) new Object[cap];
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
    public LongObjLinearProbingHashMap(int initialCapacity, float loadFactor, final HashBehavior<Long> hashBehavior, boolean autoShrink) {
        this.capacity = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(initialCapacity, 2)));
        this.posMask = this.capacity - 1;
        final float rawLoadFactor = InternalCollectionUtil.checkHashLoadFactor(loadFactor, 0.2f, 0.95f);
        this.loadFactor = autoShrink ? -rawLoadFactor : rawLoadFactor;
        this.hashBehavior = Objects.requireNonNull(hashBehavior);

        final int fullCap = this.capacity + 1;
        this.keyTable = this.newKeyTable(fullCap);
        this.valueTable = this.newValueTable(fullCap);
        this.calculateThreshold();
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public LongObjLinearProbingHashMap(int initialCapacity, final HashBehavior<Long> hashBehavior) {
        this(initialCapacity, 0.75f, hashBehavior, false);
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     */
    public LongObjLinearProbingHashMap(int initialCapacity) {
        this(initialCapacity, HashContainer.DEFAULT_LOAD_FACTOR, HashBehaviorFactory.fibonacci(), false);
    }

    public LongObjLinearProbingHashMap() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public LongObjLinearProbingHashMap(final Map<? extends Long, ? extends V> source, float loadFactor, final HashBehavior<Long> hashBehavior) {
        this(Math.max(source.size(), 2), loadFactor, hashBehavior, false);
        this.putAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public LongObjLinearProbingHashMap(final Map<? extends Long, ? extends V> source,final HashBehavior<Long> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public LongObjLinearProbingHashMap(final Map<? extends Long, ? extends V> source) {
        this(source, HashBehaviorFactory.fibonacci());
    }

    public void resize(int newCapacity) {
        if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
        final int minSize = InternalCollectionUtil.getHashTableCapacity(this.size + 1, this.getLoadFactor()),
                newTargetCap = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))),
                newCap = Math.max(minSize, newTargetCap);
        if (newCap == this.capacity) return;

        final int newMask = newCap - 1, fullCap = newCap + 1, oldCap;
        final long[] newKey = this.newKeyTable(fullCap), oldKey = this.keyTable;
        final V[] newValue = this.newValueTable(fullCap), oldValue = this.valueTable;

        if (this.size > 0) {
            oldCap = this.capacity;
            for (int i = -1; ++i < oldCap;) {
                final long currKey;
                if ((currKey = oldKey[i]) != ((long) NULL_SLOT)) {
                    int pos = this.hashBehavior.hashing(currKey) & newMask;
                    while (newKey[pos] != ((long) NULL_SLOT)) {
                        pos = (pos + 1) & newMask;
                    }
                    newKey[pos] = currKey;
                    newValue[pos] = oldValue[i];
                }
            }
            if (this.withNullKey()) {
                newKey[newCap] = oldKey[oldCap];
                newValue[newCap] = oldValue[oldCap];
            }
        }

        this.capacity = newCap;
        this.posMask = newMask;
        this.keyTable = newKey;
        this.valueTable = newValue;
        this.calculateThreshold();
    }

    public void reserve(int newMaxSize) {
        if (newMaxSize < 1) throw new IllegalArgumentException("Not a valid size: '" + newMaxSize + '\'');
        final int reqCap = InternalCollectionUtil.getHashTableCapacity(newMaxSize + 1, this.getLoadFactor());
        if (reqCap > this.capacity()) this.resize(reqCap);
    }

    protected V removeNull(final long[] keyL) {
        final int capL = this.capacity;
        final V[] valueL = this.valueTable;
        final V result = valueL[capL];
        this.threshold = ~this.threshold;
        keyL[capL] = ((long) NULL_SLOT);
        valueL[capL] = null;
        this.size--;
        return result;
    }

    protected V removeAndShift(final long[] keyL, int currPos) {
        final V[] valueL = this.valueTable;
        final V result = valueL[currPos];

        final int maskL = this.posMask;
        int lastHole = -1;
        long currKey;
        for (int holePos = currPos, nextPos = holePos, dist = 1; (currKey = keyL[nextPos = (nextPos + 1) & maskL]) != ((long) NULL_SLOT); dist++) {
            if (((nextPos - (this.hashBehavior.hashing(currKey) & maskL)) & maskL) >= dist) {
                keyL[holePos] = currKey;
                valueL[holePos] = valueL[nextPos];
                holePos = lastHole = nextPos;
                dist = 0;
            }
        }
        if (lastHole == -1) lastHole = currPos;
        keyL[lastHole] = ((long) NULL_SLOT);
        valueL[lastHole] = null;
        this.size--;
        return result;
    }

    protected void removeAt(final long[] keyL, int pos) {
        if (pos != this.capacity) this.removeAndShift(keyL, pos); else this.removeNull(keyL);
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

    protected int find(final long key) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(key, ((long) NULL_SLOT))) {
            return this.withNullKey() ? this.capacity : ~this.capacity;
        }

        final int maskL = this.posMask;
        final long[] keyL = this.keyTable;
        int pos = behavior.hashing(key);
        for (long currKey; (currKey = keyL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                return pos;
            }
        }
        return ~pos;
    }

    protected V insert(int pos, final long key, final V value) {
        final int realPos = ~pos;
        if (realPos == this.capacity) this.threshold = ~this.threshold;
        this.keyTable[realPos] = key;
        this.valueTable[realPos] = value;
        this.checkExpand();
        return value;
    }

    public V get(long key) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(key, ((long) NULL_SLOT))) return this.withNullKey() ? this.valueTable[this.capacity] : this.defVal;

        final int maskL = this.posMask;
        final long[] keyL = this.keyTable;
        long currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) return this.valueTable[pos];
        }
        return this.defVal;
    }

    public V getOrDefault(long key, V defaultValue) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(key, ((long) NULL_SLOT))) return this.withNullKey() ? this.valueTable[this.capacity] : defaultValue;

        final int maskL = this.posMask;
        final long[] keyL = this.keyTable;
        long currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) return this.valueTable[pos];
        }
        return defaultValue;
    }

    public V put(long key, V value) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(key, ((long) NULL_SLOT))) {
            final V[] valueL = this.valueTable;
            final V result;
            final int capL = this.capacity;
            if (this.withNullKey()) {
                result = valueL[capL];
            } else {
                result = this.defVal;
                this.threshold = ~this.threshold;
                this.keyTable[capL] = key;
                this.checkExpand();
            }
            valueL[capL] = value;
            return result;
        }

        final int maskL = this.posMask;
        final long[] keyL = this.keyTable;
        int pos = behavior.hashing(key);
        for (long currKey; (currKey = keyL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                final V[] valueL;
                final V oldValue = (valueL = this.valueTable)[pos];
                valueL[pos] = value;
                return oldValue;
            }
        }
        keyL[pos] = key;
        this.valueTable[pos] = value;
        this.checkExpand();
        return this.defVal;
    }

    public V putIfAbsent(long key, V value) {
        final int pos;
        if ((pos = this.find(key)) < 0) {
            this.insert(pos, key, value);
            return this.defVal;
        }
        final V[] valueL;
        if ((valueL = this.valueTable)[pos] != null) return valueL[pos];
        valueL[pos] = value;
        return null;
    }

    public V remove(long key) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(key, ((long) NULL_SLOT))) {
            if (this.withNullKey()) {
                final V result = this.removeNull(this.keyTable);
                this.checkAutoShrink();
                return result;
            }
            return this.defVal;
        }

        final int maskL = this.posMask;
        final long[] keyL = this.keyTable;
        long currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                final V result = this.removeAndShift(keyL, pos);
                this.checkAutoShrink();
                return result;
            }
        }
        return this.defVal;
    }

    public boolean remove(long key, Object value) {
        final int pos;
        if ((pos = this.find(key)) > -1 && Objects.equals(value, this.valueTable[pos])) {
            this.removeAt(this.keyTable, pos);
            this.checkAutoShrink();
            return true;
        }
        return false;
    }

    public V replace(long key, V value) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(key, ((long) NULL_SLOT))) {
            if (this.withNullKey()) {
                final V[] valueL;
                final V result = (valueL = this.valueTable)[this.capacity];
                valueL[this.capacity] = value;
                return result;
            }
            return this.defVal;
        }

        final int maskL = this.posMask;
        final long[] keyL = this.keyTable;
        long currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= this.posMask]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                final V[] valueL;
                final V result = (valueL = this.valueTable)[pos];
                valueL[pos] = value;
                return result;
            }
        }
        return this.defVal;
    }

    public boolean replace(long key, V oldValue, V newValue) {
        final int pos;
        final V[] valueL;
        if ((pos = this.find(key)) > -1 && Objects.equals(oldValue, (valueL = this.valueTable)[pos])) {
            valueL[pos] = newValue;
            return true;
        }
        return false;
    }

    public V computeIfAbsent(long key, LongFunction<? extends V> mappingFunction) {
        final int pos;
        final V[] valueL = this.valueTable;
        final V currValue;
        if ((pos = this.find(key)) > -1 && (currValue = valueL[pos]) != null) return currValue;

        final V newValue = mappingFunction.apply(key);
        if (newValue != null) return pos < 0 ? this.insert(pos, key, newValue) : (valueL[pos] = newValue);
        return this.defVal;
    }

    public V computeIfPresent(long key, LongObjBiFunction<? super V, ? extends V> remappingFunction) {
        final int pos;
        final V[] valueL;
        if ((pos = this.find(key)) < 0 || (valueL = this.valueTable)[pos] == null) return this.defVal;

        final V newValue = remappingFunction.apply(key, valueL[pos]);
        if (newValue != null) return valueL[pos] = newValue;
        this.removeAt(this.keyTable, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public V compute(long key, LongObjBiFunction<? super V, ? extends V> remappingFunction) {
        final int pos;
        final V[] valueL = this.valueTable;
        final V newValue = remappingFunction.apply(key, (pos = this.find(key)) < 0 ? null : valueL[pos]);
        if (newValue != null) return pos < 0 ? this.insert(pos, key, newValue) : (valueL[pos] = newValue);

        if (pos > -1) {
            this.removeAt(this.keyTable, pos);
            this.checkAutoShrink();
        }
        return this.defVal;
    }

    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        final int pos;
        if ((pos = this.find(key)) < 0) return this.insert(pos, key, value);

        final V[] valueL;
        final V oldValue;
        final V newValue = (oldValue = (valueL = this.valueTable)[pos]) != null ? remappingFunction.apply(oldValue, value) : value;
        if (newValue != null) {
            return valueL[pos] = newValue;
        }
        this.removeAt(this.keyTable, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public V update(long key, Function<? super V, ? extends V> updateFunction) {
        final int pos;
        final V[] valueL = this.valueTable;
        final V newValue = updateFunction.apply((pos = this.find(key)) < 0 ? this.defVal : valueL[pos]);
        return pos < 0 ? this.insert(pos, key, newValue) : (valueL[pos] = newValue);
    }

    public V remapping(long key, LongObjBiFunction<? super V, ? extends Long> remappingFunction, BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        final int pos;
        if ((pos = this.find(key)) < 0) return this.defVal;

        final V currValue;
        final Long newKey = remappingFunction.apply(key, currValue = this.valueTable[pos]);
        final long rawKey = newKey != null ? newKey : 0;
        final boolean sameKey = this.hashBehavior.equals(rawKey, key);

        if (newKey == null || !sameKey) {
            this.removeAt(this.keyTable, pos);
            this.checkAutoShrink();
        }
        if (newKey == null) return this.defVal;
        if (sameKey) return currValue;

        final int newPos;
        if ((newPos = this.find(rawKey)) < 0) return this.insert(newPos, rawKey, currValue);

        final V[] newValueL;
        final V newValue = mergeFunction.apply((newValueL = this.valueTable)[newPos], currValue);
        if (newValue != null) return newValueL[newPos] = newValue;
        this.removeAt(this.keyTable, newPos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public void swap(Map<Long, V> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof LongObjLinearProbingHashMap<?>) {
            final LongObjLinearProbingHashMap<V> src = (LongObjLinearProbingHashMap<V>) source;
            if (Objects.equals(src.hashBehavior, this.hashBehavior) && this.getLoadFactor() == src.getLoadFactor()) {
                final int currCap = this.capacity, srcCap = src.capacity,
                        currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask,
                        currThreshold = this.threshold, srcThreshold = src.threshold;
                final long[] currKey = this.keyTable, srcKey = src.keyTable;
                final V[] currValue = this.valueTable, srcValue = src.valueTable;

                src.capacity = currCap;
                src.size = currSize;
                src.posMask = currMask;
                src.threshold = currThreshold;
                src.keyTable = currKey;
                src.valueTable = currValue;
                this.capacity = srcCap;
                this.size = srcSize;
                this.posMask = srcMask;
                this.threshold = srcThreshold;
                this.keyTable = srcKey;
                this.valueTable = srcValue;
                return;
            }
        }
        if (this.isEmpty()) {
            this.putAll(source);
            source.clear();
        } else {
            final int capL = this.capacity, fullLength;
            final long[] oldKeyL, keyL = Arrays.copyOf(oldKeyL = this.keyTable, fullLength = oldKeyL.length);
            final V[] valueL = Arrays.copyOf(this.valueTable, fullLength);

            this.clear();
            this.putAll(source);
            source.clear();
            for (int pos = -1; ++pos < capL;) {
                final long currKey;
                if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                    source.put(currKey, valueL[pos]);
                }
            }

            if (this.withNullKey()) source.put(keyL[capL], valueL[capL]);
        }
    }

    public boolean swapAt(long from, long to) {
        final int posA = this.find(from);
        if (posA < 0) return false;
        final int posB = this.find(to);
        if (posB < 0) return false;

        final V[] valueL = this.valueTable;
        final V tmpValue = valueL[posA];
        valueL[posA] = valueL[posB];
        valueL[posB] = tmpValue;
        return true;
    }

    public boolean containsKey(long key) {
        final HashBehavior<Long> behavior = this.hashBehavior;
        if (behavior.equals(key, ((long) NULL_SLOT))) return this.withNullKey();

        final int maskL = this.posMask;
        final long[] keyL = this.keyTable;
        long currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) return true;
        }
        return false;
    }

    public boolean containsValue(Object value) {
        if (this.isEmpty()) return false;

        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        final V[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            if (keyL[pos] != ((long) NULL_SLOT) && Objects.equals(value, valueL[pos])) return true;
        }

        return this.withNullKey() && Objects.equals(value, valueL[capL]);
    }

    public void forEach(LongObjBiConsumer<? super V> action) {
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        final V[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final long currKey;
            if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                action.accept(currKey, valueL[pos]);
            }
        }

        if (this.withNullKey()) action.accept(keyL[capL], valueL[capL]);
    }

    public void replaceAll(LongObjBiFunction<? super V, ? extends V> function) {
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        final V[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final long currKey;
            if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                valueL[pos] = function.apply(currKey, valueL[pos]);
            }
        }

        if (this.withNullKey()) {
            valueL[capL] = function.apply(keyL[capL], valueL[capL]);
        }
    }

    public boolean removeIf(@NotNull LongObjBiPredicate<? super V> filter) {
        if (this.isEmpty()) return false;

        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        final V[] valueL = this.valueTable;
        int remainingL = this.size;
        boolean result = false;
        for (int pos = -1; ++pos < capL && remainingL > 0;) {
            final long currKey;
            if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                remainingL--;
                if (filter.test(currKey, valueL[pos])) {
                    this.removeAndShift(keyL, pos);
                    result = true;
                }
            }
        }

        if (this.withNullKey() && filter.test(keyL[capL], valueL[capL])) {
            this.removeNull(keyL);
            result = true;
        }
        this.checkAutoShrink();
        return result;
    }

    public void putAll(Map<? extends Long, ? extends V> m) {
        if (m == this || m.isEmpty()) return;
        if (m.size() >= this.remaining()) this.reserve(this.size + m.size() + 1);
        if (m instanceof LongObjLinearProbingHashMap<?>) {
            final LongObjLinearProbingHashMap<?> cast = (LongObjLinearProbingHashMap<?>) m;
            final int capL = cast.capacity;
            final long[] keyL = cast.keyTable;
            final V[] valueL = (V[]) cast.valueTable;
            for (int pos = -1; ++pos < capL;) {
                final long currKey;
                if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                    this.put(currKey, valueL[pos]);
                }
            }

            if (cast.withNullKey()) this.put(keyL[capL], valueL[capL]);
        } else m.forEach(this::put);
    }

    public boolean isAutoShrink() {
        return this.loadFactor < 0.0f;
    }

    public boolean withNullKey() {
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

    public V getDefaultReturnValue() {
        return this.defVal;
    }

    public V setDefaultReturnValue(V newDefault) {
        final V oldDef = this.defVal;
        this.defVal = newDefault;
        return oldDef;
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

    public LongSet keySet() {
        return new KeySet();
    }

    public ObjCollection<V> values() {
        return new ValueCollection();
    }

    public EntrySetExt<LongObjMap.Entry<V>> entrySetRaw() {
        return new MapEntrySet();
    }

    public long[] keyTable() {
        return this.keyTable;
    }

    public V[] valueTable() {
        return this.valueTable;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        Arrays.fill(this.keyTable, ((long) NULL_SLOT));
        Arrays.fill(this.valueTable, null);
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
            final int fullCap = newCap + 1;
            this.keyTable = this.newKeyTable(fullCap);
            this.valueTable = this.newValueTable(fullCap);
            this.calculateThreshold();
        }
    }

    public int hashCode() {
        if (this.isEmpty()) return 0;

        int result = 0;
        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        final V[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final long currKey;
            if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                result += Long.hashCode(currKey) ^ Objects.hashCode(valueL[pos]);
            }
        }

        if (this.withNullKey()) result += Long.hashCode(keyL[capL]) ^ Objects.hashCode(valueL[capL]);
        return result;
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof Map<?, ?>) {
            final Map<?, ?> castMap = (Map<?, ?>) o;
            if (castMap.size() != this.size()) return false;
            try {
                if (castMap instanceof LongObjLinearProbingHashMap<?>) {
                    final LongObjLinearProbingHashMap<?> cast = (LongObjLinearProbingHashMap<?>) castMap;
                    if (this.withNullKey() != cast.withNullKey()) return false;
                    final long[] currKeyL = this.keyTable, srcKeyL = cast.keyTable;
                    final V[] currValueL = this.valueTable, srcValueL = (V[]) cast.valueTable;

                    final int srcCap = cast.capacity;
                    for (int srcPos = -1; ++srcPos < srcCap;) {
                        final long srcKey;
                        if ((srcKey = srcKeyL[srcPos]) != ((long) NULL_SLOT)) {
                            final int currPos = this.find(srcKey);
                            if (currPos < 0) return false;

                            final V currValue = currValueL[currPos], srcValue = srcValueL[srcPos];
                            if (srcValue == null && currValue != null || srcValue != null && !srcValue.equals(currValue)) return false;
                        }
                    }
                    if (this.withNullKey()) return currKeyL[this.capacity] == srcKeyL[srcCap] && Objects.equals(currValueL[this.capacity], srcValueL[srcCap]);
                } else {
                    final V[] currValueL = this.valueTable;
                    for (Map.Entry<?, ?> entry : castMap.entrySet()) {
                        final Long srcKey = (Long) entry.getKey();
                        final V srcValue = (V) entry.getValue();
                        final int currPos = this.find(srcKey);
                        if (currPos < 0) return false;

                        final V currValue = currValueL[currPos];
                        if (srcValue == null && currValue != null || srcValue != null && !srcValue.equals(currValue)) return false;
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
        if (this.isEmpty()) return "{}";

        final StringBuilder sb = new StringBuilder();
        sb.append('{');
        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        final V[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final long currKey;
            if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                final V currValue;
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append(currKey)
                        .append('=')
                        .append((currValue = valueL[pos]) != this ? currValue : "(this Map)");
            }
        }

        if (this.withNullKey()) {
            final V currValue;
            if (sb.length() > 1) sb.append(',').append(' ');
            sb.append(keyL[capL])
                    .append('=')
                    .append((currValue = valueL[capL]) != this ? currValue : "(this Map)");
        }
        sb.append('}');
        return sb.toString();
    }

    public Object clone() {
        LongObjLinearProbingHashMap<V> result;
        try {
            result = (LongObjLinearProbingHashMap<V>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        result.keyTable = this.keyTable.clone();
        result.valueTable = this.valueTable.clone();
        return result;
    }

    private void writeObject(java.io.ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        final V[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final long currKey;
            if ((currKey = keyL[pos]) != ((long) NULL_SLOT)) {
                out.writeLong(currKey);
                out.writeObject(valueL[pos]);
            }
        }

        if (this.withNullKey()) {
            out.writeLong(keyL[capL]);
            out.writeObject(valueL[capL]);
        }
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        final float checkLoadFactor = this.getLoadFactor();
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehavior);
        InternalCollectionUtil.SerialCheck.ioCheckHashLoadFactor(checkLoadFactor, 0.2f, 0.95f);
        InternalCollectionUtil.SerialCheck.ioCheckSize(this.size, 0, HashContainer.MAXIMUM_CAPACITY);
        this.capacity = InternalCollectionUtil.SerialCheck.ioGetHashTableCapacity(this.size, checkLoadFactor, HashContainer.MAXIMUM_CAPACITY);
        final int maskL = this.posMask = this.capacity - 1;
        final int fullCap = this.capacity + 1;
        final long[] keyL = this.keyTable = this.newKeyTable(fullCap);
        final V[] valueL = this.valueTable = this.newValueTable(fullCap);
        this.threshold = 0;

        final HashBehavior<Long> behavior = this.hashBehavior;
        for (int i = this.size; i-- > 0;) {
            final long currKey = in.readLong();
            final V currValue = (V) in.readObject();
            int pos;
            if (behavior.equals(currKey, ((long) NULL_SLOT))) {
                if (this.withNullKey()) InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
                pos = this.capacity;
                this.threshold = ~0;
            } else {
                pos = behavior.hashing(currKey) & maskL;
                long findKey;
                while ((findKey = keyL[pos]) != ((long) NULL_SLOT)) {
                    if (behavior.equals(currKey, findKey)) InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
                    pos = (pos + 1) & maskL;
                }
            }
            keyL[pos] = currKey;
            valueL[pos] = currValue;
        }
        this.calculateThreshold();
    }

    protected long[] prepareArray(final long[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return this.newKeyTable(sizeL);
        if (a.length > sizeL) a[sizeL] = 0;
        return a;
    }

    protected long[] keyToArray(final long[] a) {
        if (this.isEmpty()) return a;

        int idx = 0;
        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        for (int pos = 0; pos < capL;) {
            final long currKey;
            if ((currKey = keyL[pos++]) != ((long) NULL_SLOT)) a[idx++] = currKey;
        }

        if (this.withNullKey()) a[idx] = keyL[capL];
        return a;
    }

    protected <T> T[] prepareArray(final T[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return InternalCollectionUtil.newEmptyArray(a, sizeL);
        if (a.length > sizeL) a[sizeL] = null;
        return a;
    }

    protected <T> T[] slotToArray(final T[] a, IntFunction<Object> function) {
        if (this.isEmpty()) return a;

        int idx = 0;
        final int capL = this.capacity;
        final long[] keyL = this.keyTable;
        for (int pos = 0; pos < capL;) {
            if (keyL[pos++] != ((long) NULL_SLOT)) a[idx++] = (T) function.apply(pos);
        }

        if (this.withNullKey()) a[idx] = (T) function.apply(capL);
        return a;
    }

    protected class Node implements LongObjMap.Entry<V> {
        protected int pos;

        protected Node update(int pos) {
            this.pos = pos;
            return this;
        }

        protected Node() {}

        protected Node(int pos) {
            this.pos = pos;
        }

        public long getKeyRaw() {
            return LongObjLinearProbingHashMap.this.keyTable[this.pos];
        }

        public V getValue() {
            return LongObjLinearProbingHashMap.this.valueTable[this.pos];
        }

        public V setValue(V newValue) {
            final int posL = this.pos;
            final V[] valueL = LongObjLinearProbingHashMap.this.valueTable;
            final V oldValue = valueL[posL];
            valueL[posL] = newValue;
            return oldValue;
        }

        public String toString() {
            final int posL = this.pos;
            return LongObjLinearProbingHashMap.this.keyTable[posL] + "=" + LongObjLinearProbingHashMap.this.valueTable[posL];
        }

        public int hashCode() {
            final int posL = this.pos;
            return Long.hashCode(LongObjLinearProbingHashMap.this.keyTable[posL]) ^ Objects.hashCode(LongObjLinearProbingHashMap.this.valueTable[posL]);
        }

        public boolean equals(Object obj) {
            if (obj == this) return true;

            if (!(obj instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> cast = (Map.Entry<?, ?>) obj;
            final int posL = this.pos;
            return Objects.equals(LongObjLinearProbingHashMap.this.keyTable[posL], cast.getKey())
                    && Objects.equals(LongObjLinearProbingHashMap.this.valueTable[posL], cast.getValue());
        }
    }

    protected abstract class MapIterator<C> {
        protected int remaining = LongObjLinearProbingHashMap.this.size;
        protected int posPre = -1;
        protected int pos = -1;

        public boolean hasNext() {
            return this.remaining > 0;
        }

        public int nextPos() {
            final int remainingL;
            if ((remainingL = this.remaining) < 1) throw new NoSuchElementException();

            final int capL = LongObjLinearProbingHashMap.this.capacity;
            if (remainingL == 1 && LongObjLinearProbingHashMap.this.withNullKey()) {
                this.remaining = 0;
                return this.posPre = this.pos = capL;
            }

            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            for (int i = this.pos + 1; true; i++) {
                if (i >= capL) throw new ConcurrentModificationException();
                if (keyL[i] != ((long) NULL_SLOT)) {
                    this.remaining--;
                    return this.posPre = this.pos = i;
                }
            }
        }

        public void remove() {
            final int posPreL;
            if ((posPreL = this.posPre) < 0) throw new IllegalStateException();
            LongObjLinearProbingHashMap.this.removeAt(LongObjLinearProbingHashMap.this.keyTable, posPreL);
            this.pos--;
            this.posPre = -1;
        }

        protected abstract void consumerProxy(C action, long key, int pos);

        public void forEachRemaining(C action) {
            int remainingL;
            if ((remainingL = this.remaining) < 1) return;
            final boolean withNullKey = LongObjLinearProbingHashMap.this.withNullKey();
            if (withNullKey) remainingL--;
            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            final int capL = LongObjLinearProbingHashMap.this.capacity;
            int i, findPre = this.posPre;
            for (i = this.pos + 1; i < capL && remainingL > 0; i++) {
                final long currKey;
                if ((currKey = keyL[i]) != ((long) NULL_SLOT)) {
                    remainingL--;
                    this.consumerProxy(action, currKey, findPre = i);
                }
            }
            if (withNullKey) {
                findPre = capL;
                this.consumerProxy(action, keyL[capL], capL);
            }
            this.remaining = 0;
            this.posPre = findPre;
            this.pos = capL;
        }
    }

    protected abstract class MapSpliterator<C, S> {
        protected int index;
        protected int limitCap;
        protected int estSize;

        protected MapSpliterator(int index, int limitCap, int estSize) {
            this.index = index;
            this.limitCap = limitCap;
            this.estSize = estSize;
        }

        protected int getLimitCap() {
            final int result;
            if ((result = this.limitCap) > -1) return result;
            this.estSize = LongObjLinearProbingHashMap.this.size;
            return this.limitCap = LongObjLinearProbingHashMap.this.capacity;
        }

        protected abstract S splitProxy(int index, int limitCap, int estSize);

        public S trySplit() {
            final int newLimit = this.getLimitCap(), newIndex = this.index, midIndex = (newIndex + newLimit) >>> 1;
            return newIndex < midIndex ? this.splitProxy(newIndex, this.index = midIndex, this.estSize >>>= 1) : null;
        }

        protected abstract void consumerProxy(C action, long key, int pos);

        public boolean tryAdvance(C action) {
            final int currLimit = this.getLimitCap();

            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            int idxL;
            for (idxL = this.index; idxL < currLimit; idxL++) {
                final long currKey;
                if ((currKey = keyL[idxL]) != ((long) NULL_SLOT)) {
                    this.consumerProxy(action, currKey, idxL);
                    this.index = idxL + 1;
                    return true;
                }
            }
            final int capL = LongObjLinearProbingHashMap.this.capacity;
            if (idxL == currLimit && idxL == capL && LongObjLinearProbingHashMap.this.withNullKey()) {
                this.consumerProxy(action, keyL[capL], capL);
                this.index = capL + 1;
                return true;
            }
            this.index = idxL;
            return false;
        }

        public void forEachRemaining(C action) {
            final int currLimit = this.getLimitCap();

            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            int idxL;
            for (idxL = this.index; idxL < currLimit; idxL++) {
                final long currKey;
                if ((currKey = keyL[idxL]) != ((long) NULL_SLOT)) this.consumerProxy(action, currKey, idxL);
            }
            final int capL = LongObjLinearProbingHashMap.this.capacity;
            if (idxL == currLimit && idxL == capL && LongObjLinearProbingHashMap.this.withNullKey()) {
                this.consumerProxy(action, keyL[capL], capL);
                idxL = capL + 1;
            }
            this.index = idxL;
        }

        public long estimateSize() {
            this.getLimitCap();
            return this.estSize;
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == LongObjLinearProbingHashMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class KeyIterator extends MapIterator<LongConsumer> implements LongIterator {
        public long nextLong() {
            return LongObjLinearProbingHashMap.this.keyTable[this.nextPos()];
        }

        protected void consumerProxy(LongConsumer action, long key, int pos) {
            action.accept(key);
        }
    }

    protected class ValueIterator extends MapIterator<Consumer<? super V>> implements Iterator<V> {
        public V next() {
            return LongObjLinearProbingHashMap.this.valueTable[this.nextPos()];
        }

        protected void consumerProxy(Consumer<? super V> action, long key, int pos) {
            action.accept(LongObjLinearProbingHashMap.this.valueTable[pos]);
        }
    }

    protected class MapEntryIterator extends MapIterator<Consumer<? super LongObjMap.Entry<V>>> implements Iterator<LongObjMap.Entry<V>> {
        public LongObjMap.Entry<V> next() {
            return new Node(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super Entry<V>> action, long key, int pos) {
            action.accept(new Node(pos));
        }
    }

    protected class MapEntryViewIterator extends MapIterator<Consumer<? super LongObjMap.Entry<V>>> implements Iterator<LongObjMap.Entry<V>> {
        protected final Node tmpEntry = new Node();

        public LongObjMap.Entry<V> next() {
            return this.tmpEntry.update(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super Entry<V>> action, long key, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }
    }

    protected class KeySpliterator extends MapSpliterator<LongConsumer, LongSpliterator> implements LongSpliterator {
        protected KeySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected LongSpliterator splitProxy(int index, int limitCap, int estSize) {
            return new KeySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(LongConsumer action, long key, int pos) {
            action.accept(key);
        }
    }

    protected class ValueSpliterator extends MapSpliterator<Consumer<? super V>, Spliterator<V>> implements Spliterator<V> {
        protected ValueSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<V> splitProxy(int index, int limitCap, int estSize) {
            return new ValueSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super V> action, long key, int pos) {
            action.accept(LongObjLinearProbingHashMap.this.valueTable[pos]);
        }

        public int characteristics() {
            return this.limitCap < 0 || this.estSize == LongObjLinearProbingHashMap.this.size ? Spliterator.SIZED : 0;
        }
    }

    protected class MapEntrySpliterator extends MapSpliterator<Consumer<? super LongObjMap.Entry<V>>, Spliterator<LongObjMap.Entry<V>>> implements Spliterator<LongObjMap.Entry<V>> {
        protected MapEntrySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<LongObjMap.Entry<V>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntrySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super LongObjMap.Entry<V>> action, long key, int pos) {
            action.accept(new Node(pos));
        }
    }

    protected class MapEntryViewSpliterator extends MapSpliterator<Consumer<? super LongObjMap.Entry<V>>, Spliterator<LongObjMap.Entry<V>>> implements Spliterator<LongObjMap.Entry<V>> {
        protected final Node tmpEntry = new Node();

        protected MapEntryViewSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<LongObjMap.Entry<V>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntryViewSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super LongObjMap.Entry<V>> action, long key, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }
    }

    protected class KeySet extends AbstractLongSet {
        public void resize(int newCapacity) {
            LongObjLinearProbingHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            LongObjLinearProbingHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(long o) {
            return LongObjLinearProbingHashMap.this.containsKey(o);
        }

        public boolean removeElement(long o) {
            final HashBehavior<Long> behavior = LongObjLinearProbingHashMap.this.hashBehavior;
            if (behavior.equals(o, 0)) {
                if (LongObjLinearProbingHashMap.this.withNullKey()) {
                    LongObjLinearProbingHashMap.this.removeNull(LongObjLinearProbingHashMap.this.keyTable);
                    LongObjLinearProbingHashMap.this.checkAutoShrink();
                    return true;
                }
                return false;
            }

            final int maskL = LongObjLinearProbingHashMap.this.posMask;
            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            long currKey;
            for (int pos = behavior.hashing(o); (currKey = keyL[pos &= maskL]) != ((long) NULL_SLOT); pos++) {
                if (behavior.equals(o, currKey)) {
                    LongObjLinearProbingHashMap.this.removeAndShift(keyL, pos);
                    LongObjLinearProbingHashMap.this.checkAutoShrink();
                    return true;
                }
            }
            return false;
        }

        public void forEach(LongConsumer action) {
            if (LongObjLinearProbingHashMap.this.isEmpty()) return;

            final int capL = LongObjLinearProbingHashMap.this.capacity;
            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            long currKey;
            for (int pos = 0; pos < capL;) {
                if ((currKey = keyL[pos++]) != ((long) NULL_SLOT)) {
                    action.accept(currKey);
                }
            }

            if (LongObjLinearProbingHashMap.this.withNullKey()) action.accept(keyL[capL]);
        }

        public boolean removeIf(@NotNull LongPredicate filter) {
            return LongObjLinearProbingHashMap.this.removeIf((l_t, l_u) -> filter.test(l_t));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return LongObjLinearProbingHashMap.this.removeIf((l_t, l_u) -> !c.contains(l_t));
        }

        public int capacity() {
            return LongObjLinearProbingHashMap.this.capacity();
        }

        public int remaining() {
            return LongObjLinearProbingHashMap.this.remaining();
        }

        public int size() {
            return LongObjLinearProbingHashMap.this.size;
        }

        public LongIterator iterator() {
            return new KeyIterator();
        }

        public LongSpliterator spliterator() {
            return new KeySpliterator(0, -1, 0);
        }

        public void clear() {
            LongObjLinearProbingHashMap.this.clear();
        }
        
        public void clear(int newCapacity) {
            LongObjLinearProbingHashMap.this.clear(newCapacity);
        }

        public long[] toArrayRaw() {
            return LongObjLinearProbingHashMap.this.keyToArray(LongObjLinearProbingHashMap.this.newKeyTable(LongObjLinearProbingHashMap.this.size));
        }

        public long[] toArray(@NotNull long[] a) {
            return LongObjLinearProbingHashMap.this.keyToArray(LongObjLinearProbingHashMap.this.prepareArray(a));
        }

        @NotNull
        public Object[] toArray() {
            return LongObjLinearProbingHashMap.this.slotToArray(new Object[LongObjLinearProbingHashMap.this.size], pos -> LongObjLinearProbingHashMap.this.keyTable[pos]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return LongObjLinearProbingHashMap.this.slotToArray(LongObjLinearProbingHashMap.this.prepareArray(a), pos -> LongObjLinearProbingHashMap.this.keyTable[pos]);
        }
    }

    protected class ValueCollection extends AbstractObjCollection<V> {
        public void resize(int newCapacity) {
            LongObjLinearProbingHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            LongObjLinearProbingHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return LongObjLinearProbingHashMap.this.containsValue(o);
        }

        public boolean removeElement(Object o) {
            if (LongObjLinearProbingHashMap.this.isEmpty()) return false;

            final int capL = LongObjLinearProbingHashMap.this.capacity;
            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            final V[] valueL = LongObjLinearProbingHashMap.this.valueTable;
            for (int pos = -1; ++pos < capL;) {
                if (keyL[pos] != ((long) NULL_SLOT) && Objects.equals(o, valueL[pos])) {
                    LongObjLinearProbingHashMap.this.removeAndShift(keyL, pos);
                    LongObjLinearProbingHashMap.this.checkAutoShrink();
                    return true;
                }
            }

            if (LongObjLinearProbingHashMap.this.withNullKey() && Objects.equals(o, valueL[capL])) {
                LongObjLinearProbingHashMap.this.removeNull(keyL);
                LongObjLinearProbingHashMap.this.checkAutoShrink();
                return true;
            }
            return false;
        }

        public void forEach(Consumer<? super V> action) {
            if (LongObjLinearProbingHashMap.this.isEmpty()) return;

            final int capL = LongObjLinearProbingHashMap.this.capacity;
            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            final V[] valueL = LongObjLinearProbingHashMap.this.valueTable;
            for (int pos = -1; ++pos < capL;) {
                if (keyL[pos] != ((long) NULL_SLOT)) {
                    action.accept(valueL[pos]);
                }
            }

            if (LongObjLinearProbingHashMap.this.withNullKey()) action.accept(valueL[capL]);
        }

        public boolean removeIf(@NotNull Predicate<? super V> filter) {
            return LongObjLinearProbingHashMap.this.removeIf((l_t, l_u) -> filter.test(l_u));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return LongObjLinearProbingHashMap.this.removeIf((l_t, l_u) -> !c.contains(l_u));
        }

        public int capacity() {
            return LongObjLinearProbingHashMap.this.capacity();
        }

        public int remaining() {
            return LongObjLinearProbingHashMap.this.remaining();
        }

        public int size() {
            return LongObjLinearProbingHashMap.this.size;
        }

        public Iterator<V> iterator() {
            return new ValueIterator();
        }

        public Spliterator<V> spliterator() {
            return new ValueSpliterator(0, -1, 0);
        }

        public void clear() {
            LongObjLinearProbingHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            LongObjLinearProbingHashMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return LongObjLinearProbingHashMap.this.slotToArray(new Object[LongObjLinearProbingHashMap.this.size], pos -> LongObjLinearProbingHashMap.this.valueTable[pos]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return LongObjLinearProbingHashMap.this.slotToArray(LongObjLinearProbingHashMap.this.prepareArray(a), pos -> LongObjLinearProbingHashMap.this.valueTable[pos]);
        }
    }

    protected class MapEntrySet extends AbstractObjSet<LongObjMap.Entry<V>> implements EntrySetExt<LongObjMap.Entry<V>> {
        protected final Node tmpEntry = new Node();

        public void resize(int newCapacity) {
            LongObjLinearProbingHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            LongObjLinearProbingHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            final Object key = entryCast.getKey(), value = entryCast.getValue();
            if (!(key instanceof Long)) return false;
            final int pos = LongObjLinearProbingHashMap.this.find(((Long) key).longValue());
            return pos > -1 && Objects.equals(value, LongObjLinearProbingHashMap.this.valueTable[pos]);
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            return LongObjLinearProbingHashMap.this.remove(entryCast.getKey(), entryCast.getValue());
        }

        protected void forEachProxy(Consumer<? super Entry<V>> action, IntFunction<LongObjMap.Entry<V>> supplier) {
            if (LongObjLinearProbingHashMap.this.isEmpty()) return;

            final int capL = LongObjLinearProbingHashMap.this.capacity;
            final long[] keyL = LongObjLinearProbingHashMap.this.keyTable;
            for (int pos = 0; pos < capL; pos++) {
                if (keyL[pos] != ((long) NULL_SLOT)) {
                    action.accept(supplier.apply(pos));
                }
            }

            if (LongObjLinearProbingHashMap.this.withNullKey()) action.accept(supplier.apply(capL));
        }

        public void forEach(Consumer<? super Entry<V>> action) {
            this.forEachProxy(action, Node::new);
        }

        public void viewForEach(Consumer<? super Entry<V>> action) {
            this.forEachProxy(action, this.tmpEntry::update);
        }

        public int capacity() {
            return LongObjLinearProbingHashMap.this.capacity();
        }

        public int remaining() {
            return LongObjLinearProbingHashMap.this.remaining();
        }

        public int size() {
            return LongObjLinearProbingHashMap.this.size;
        }

        public Iterator<LongObjMap.Entry<V>> iterator() {
            return new MapEntryIterator();
        }

        public Spliterator<LongObjMap.Entry<V>> spliterator() {
            return new MapEntrySpliterator(0, -1, 0);
        }

        public Iterator<LongObjMap.Entry<V>> viewIterator() {
            return new MapEntryViewIterator();
        }

        public Spliterator<LongObjMap.Entry<V>> viewSpliterator() {
            return new MapEntryViewSpliterator(0, -1, 0);
        }

        public void clear() {
            LongObjLinearProbingHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            LongObjLinearProbingHashMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return LongObjLinearProbingHashMap.this.slotToArray(new Object[LongObjLinearProbingHashMap.this.size], Node::new);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return LongObjLinearProbingHashMap.this.slotToArray(LongObjLinearProbingHashMap.this.prepareArray(a), Node::new);
        }
    }
}
