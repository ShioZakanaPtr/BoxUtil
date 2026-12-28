package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import io.github.shiozakanaptr.acext.api.collection.HashContainer;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongIterator;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSpliterator;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjLongMap;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjSet;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.collection.longtype.AbstractLongCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.LongPredicate;
import io.github.shiozakanaptr.acext.util.function.longtype.LongLongBiFunction;
import io.github.shiozakanaptr.acext.util.function.longtype.LongUnaryOperator;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiConsumer;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiFunction;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiOperator;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiPredicate;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.*;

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
 * @param <K> the type of keys maintained by this map
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"unchecked", "UnusedReturnValue", "unused", "NullableProblems", "deprecation", "RedundantCast"})
public class ObjLongLinearProbingHashMap<K> implements ObjLongMap<K>, HashContainer<K>, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static Object NULL_SLOT = null;

    protected transient int capacity;
    protected transient int posMask;
    protected int size = 0;
    protected final float loadFactor;
    protected transient int threshold = 0;
    protected long defVal = 0;
    protected final HashBehavior<K> hashBehavior;
    protected transient K[] keyTable;
    protected transient long[] valueTable;

    protected K[] newKeyTable(int cap) {
        return (K[]) new Object[cap];
    }

    protected long[] newValueTable(int cap) {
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
    public ObjLongLinearProbingHashMap(int initialCapacity, float loadFactor, final HashBehavior<K> hashBehavior, boolean autoShrink) {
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
    public ObjLongLinearProbingHashMap(int initialCapacity, final HashBehavior<K> hashBehavior) {
        this(initialCapacity, 0.75f, hashBehavior, false);
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     */
    public ObjLongLinearProbingHashMap(int initialCapacity) {
        this(initialCapacity, HashContainer.DEFAULT_LOAD_FACTOR, HashBehaviorFactory.fibonacci(), false);
    }

    public ObjLongLinearProbingHashMap() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLongLinearProbingHashMap(final Map<? extends K, ? extends Long> source, float loadFactor, final HashBehavior<K> hashBehavior) {
        this(Math.max(source.size(), 2), loadFactor, hashBehavior, false);
        this.putAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLongLinearProbingHashMap(final Map<? extends K, ? extends Long> source, final HashBehavior<K> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public ObjLongLinearProbingHashMap(final Map<? extends K, ? extends Long> source) {
        this(source, HashBehaviorFactory.fibonacci());
    }

    public void resize(int newCapacity) {
        if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
        final int minSize = InternalCollectionUtil.getHashTableCapacity(this.size + 1, this.getLoadFactor()),
                newTargetCap = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))),
                newCap = Math.max(minSize, newTargetCap);
        if (newCap == this.capacity) return;

        final int newMask = newCap - 1, fullCap = newCap + 1, oldCap;
        final K[] newKey = this.newKeyTable(fullCap), oldKey = this.keyTable;
        final long[] newValue = this.newValueTable(fullCap), oldValue = this.valueTable;

        if (this.size > 0) {
            oldCap = this.capacity;
            for (int i = -1; ++i < oldCap;) {
                final K currKey;
                if ((currKey = oldKey[i]) != ((K) NULL_SLOT)) {
                    int pos = this.hashBehavior.hashing(currKey) & newMask;
                    while (newKey[pos] != ((K) NULL_SLOT)) {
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

    protected long removeNull(final K[] keyL) {
        final int capL = this.capacity;
        final long[] valueL = this.valueTable;
        final long result = valueL[capL];
        this.threshold = ~this.threshold;
        keyL[capL] = ((K) NULL_SLOT);
        this.size--;
        return result;
    }

    protected long removeAndShift(final K[] keyL, int currPos) {
        final long[] valueL = this.valueTable;
        final long result = valueL[currPos];

        final int maskL = this.posMask;
        int lastHole = -1;
        K currKey;
        for (int holePos = currPos, nextPos = holePos, dist = 1; (currKey = keyL[nextPos = (nextPos + 1) & maskL]) != ((K) NULL_SLOT); dist++) {
            if (((nextPos - (this.hashBehavior.hashing(currKey) & maskL)) & maskL) >= dist) {
                keyL[holePos] = currKey;
                valueL[holePos] = valueL[nextPos];
                holePos = lastHole = nextPos;
                dist = 0;
            }
        }
        if (lastHole == -1) lastHole = currPos;
        keyL[lastHole] = ((K) NULL_SLOT);
        this.size--;
        return result;
    }

    protected void removeAt(final K[] keyL, int pos) {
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

    protected int find(final Object key) {
        final HashBehavior<K> behavior = this.hashBehavior;
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            return this.withNullKey() ? this.capacity : ~this.capacity;
        }

        final int maskL = this.posMask;
        final K[] keyL = this.keyTable;
        int pos = behavior.hashing(key);
        for (K currKey; (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                return pos;
            }
        }
        return ~pos;
    }

    protected long insert(int pos, final K key, final long value) {
        final int realPos = ~pos;
        if (realPos == this.capacity) this.threshold = ~this.threshold;
        this.keyTable[realPos] = key;
        this.valueTable[realPos] = value;
        this.checkExpand();
        return value;
    }

    public long getRaw(Object key) {
        final HashBehavior<K> behavior = this.hashBehavior;
        if (behavior.equals(key, ((K) NULL_SLOT))) return this.withNullKey() ? this.valueTable[this.capacity] : this.defVal;

        final int maskL = this.posMask;
        final K[] keyL = this.keyTable;
        K currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) return this.valueTable[pos];
        }
        return this.defVal;
    }

    public long getOrDefault(Object key, long defaultValue) {
        final HashBehavior<K> behavior = this.hashBehavior;
        if (behavior.equals(key, ((K) NULL_SLOT))) return this.withNullKey() ? this.valueTable[this.capacity] : defaultValue;

        final int maskL = this.posMask;
        final K[] keyL = this.keyTable;
        K currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) return this.valueTable[pos];
        }
        return defaultValue;
    }

    public long put(K key, long value) {
        final HashBehavior<K> behavior = this.hashBehavior;
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            final long[] valueL = this.valueTable;
            final long result;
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
        final K[] keyL = this.keyTable;
        int pos = behavior.hashing(key);
        for (K currKey; (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                final long[] valueL;
                final long oldValue = (valueL = this.valueTable)[pos];
                valueL[pos] = value;
                return oldValue;
            }
        }
        keyL[pos] = key;
        this.valueTable[pos] = value;
        this.checkExpand();
        return this.defVal;
    }

    public long putIfAbsent(K key, long value) {
        final int pos;
        if ((pos = this.find(key)) < 0) {
            this.insert(pos, key, value);
            return this.defVal;
        }
        return this.valueTable[pos];
    }

    public long getAndAdd(K key, long delta) {
        final int pos;
        if ((pos = this.find(key)) < 0) {
            final long defValue;
            this.insert(pos, (K) key, (long) ((defValue = this.defVal) + delta));
            return defValue;
        }
        final long[] valueL;
        final long oldValue = (valueL = this.valueTable)[pos];
        valueL[pos] += delta;
        return oldValue;
    }

    public long removeRaw(Object key) {
        final HashBehavior<K> behavior = this.hashBehavior;
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            if (this.withNullKey()) {
                final long result = this.removeNull(this.keyTable);
                this.checkAutoShrink();
                return result;
            }
            return this.defVal;
        }

        final int maskL = this.posMask;
        final K[] keyL = this.keyTable;
        K currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                final long result = this.removeAndShift(keyL, pos);
                this.checkAutoShrink();
                return result;
            }
        }
        return this.defVal;
    }

    public boolean remove(Object key, long value) {
        final int pos;
        if ((pos = this.find(key)) > -1 && value == this.valueTable[pos]) {
            this.removeAt(this.keyTable, pos);
            this.checkAutoShrink();
            return true;
        }
        return false;
    }

    public long replace(K key, long value) {
        final HashBehavior<K> behavior = this.hashBehavior;
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            if (this.withNullKey()) {
                final long[] valueL;
                final long result = (valueL = this.valueTable)[this.capacity];
                valueL[this.capacity] = value;
                return result;
            }
            return this.defVal;
        }

        final int maskL = this.posMask;
        final K[] keyL = this.keyTable;
        K currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) {
                final long[] valueL;
                final long result = (valueL = this.valueTable)[pos];
                valueL[pos] = value;
                return result;
            }
        }
        return this.defVal;
    }

    public boolean replace(K key, long oldValue, long newValue) {
        final int pos;
        final long[] valueL;
        if ((pos = this.find(key)) > -1 && oldValue == (valueL = this.valueTable)[pos]) {
            valueL[pos] = newValue;
            return true;
        }
        return false;
    }

    public long computeIfAbsentRaw(K key, Function<? super K, ? extends Long> mappingFunction) {
        final int pos;
        if ((pos = this.find(key)) > -1) return this.valueTable[pos];

        final Long newValue = mappingFunction.apply(key);
        if (newValue != null) {
            return this.insert(pos, key, newValue);
        }
        return this.defVal;
    }

    public long computeIfPresent(K key, ObjLongBiFunction<? super K, ? extends Long> remappingFunction) {
        final int pos;
        if ((pos = this.find(key)) < 0) return this.defVal;

        final long[] valueL;
        final Long newValue = remappingFunction.apply(key, (valueL = this.valueTable)[pos]);
        if (newValue != null) {
            return valueL[pos] = newValue;
        }
        this.removeAt(this.keyTable, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public long compute(K key, ObjLongBiFunction<? super K, ? extends Long> remappingFunction) {
        final int pos;
        final long[] valueL = this.valueTable;
        final Long newValue = remappingFunction.apply(key, (pos = this.find(key)) < 0 ? this.defVal : valueL[pos]);
        if (newValue != null) {
            return pos < 0 ? this.insert(pos, key, newValue) : (valueL[pos] = newValue);
        }

        if (pos > -1) {
            this.removeAt(this.keyTable, pos);
            this.checkAutoShrink();
        }
        return this.defVal;
    }

    public long merge(K key, long value, LongLongBiFunction<? extends Long> remappingFunction) {
        final int pos;
        if ((pos = this.find(key)) < 0) return this.insert(pos, key, value);

        final long[] valueL;
        final Long newValue = remappingFunction.apply((valueL = this.valueTable)[pos], value);
        if (newValue != null) {
            return valueL[pos] = newValue;
        }
        this.removeAt(this.keyTable, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public long update(K key, LongUnaryOperator updateFunction) {
        final int pos;
        final long[] valueL = this.valueTable;
        final long newValue = updateFunction.apply((pos = this.find(key)) < 0 ? this.defVal : valueL[pos]);
        return pos < 0 ? this.insert(pos, key, newValue) : (valueL[pos] = newValue);
    }

    public long remapping(K key, ObjLongBiFunction<? super K, ? extends K> remappingFunction, LongLongBiFunction<? extends Long> mergeFunction) {
        final int pos;
        if ((pos = this.find(key)) < 0) return this.defVal;

        final long currValue;
        final K newKey = remappingFunction.apply(key, currValue = this.valueTable[pos]);
        final boolean sameKey = this.hashBehavior.equals(newKey, key);

        if (newKey == null || !sameKey) {
            this.removeAt(this.keyTable, pos);
            this.checkAutoShrink();
        }
        if (newKey == null) return this.defVal;
        if (sameKey) return currValue;

        final int newPos;
        if ((newPos = this.find(newKey)) < 0) return this.insert(newPos, newKey, currValue);

        final long[] newValueL;
        final Long newValue = mergeFunction.apply((newValueL = this.valueTable)[newPos], currValue);
        if (newValue != null) return newValueL[newPos] = newValue;
        this.removeAt(this.keyTable, newPos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public void swap(Map<K, Long> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof ObjLongLinearProbingHashMap<?>) {
            final ObjLongLinearProbingHashMap<K> src = (ObjLongLinearProbingHashMap<K>) source;
            if (Objects.equals(src.hashBehavior, this.hashBehavior) && this.getLoadFactor() == src.getLoadFactor()) {
                final int currCap = this.capacity, srcCap = src.capacity,
                        currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask,
                        currThreshold = this.threshold, srcThreshold = src.threshold;
                final K[] currKey = this.keyTable, srcKey = src.keyTable;
                final long[] currValue = this.valueTable, srcValue = src.valueTable;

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
            final K[] oldKeyL, keyL = Arrays.copyOf(oldKeyL = this.keyTable, fullLength = oldKeyL.length);
            final long[] valueL = Arrays.copyOf(this.valueTable, fullLength);

            this.clear();
            this.putAll(source);
            source.clear();
            for (int pos = 0; pos < capL; pos++) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    source.put(currKey, valueL[pos]);
                }
            }

            if (this.withNullKey()) source.put(keyL[capL], valueL[capL]);
        }
    }

    public boolean swapAt(K from, K to) {
        final int posA = this.find(from);
        if (posA < 0) return false;
        final int posB = this.find(to);
        if (posB < 0) return false;

        final long[] valueL = this.valueTable;
        final long tmpValue = valueL[posA];
        valueL[posA] = valueL[posB];
        valueL[posB] = tmpValue;
        return true;
    }

    public boolean containsKey(Object key) {
        final HashBehavior<K> behavior = this.hashBehavior;
        if (behavior.equals(key, ((K) NULL_SLOT))) return this.withNullKey();

        final int maskL = this.posMask;
        final K[] keyL = this.keyTable;
        K currKey;
        for (int pos = behavior.hashing(key); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
            if (behavior.equals(key, currKey)) return true;
        }
        return false;
    }

    public boolean containsValue(long value) {
        if (this.isEmpty()) return false;

        final int capL = this.capacity;
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            if (keyL[pos] != ((K) NULL_SLOT) && value == valueL[pos]) return true;
        }

        return this.withNullKey() && value == valueL[capL];
    }

    public void forEach(ObjLongBiConsumer<? super K> action) {
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final K currKey;
            if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                action.accept(currKey, valueL[pos]);
            }
        }

        if (this.withNullKey()) action.accept(keyL[capL], valueL[capL]);
    }

    public void replaceAll(ObjLongBiOperator<? super K> function) {
        if (this.isEmpty()) return;

        final int capL = this.capacity;
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final K currKey;
            if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                valueL[pos] = function.apply(currKey, valueL[pos]);
            }
        }

        if (this.withNullKey()) {
            valueL[capL] = function.apply(keyL[capL], valueL[capL]);
        }
    }

    public boolean removeIf(@NotNull ObjLongBiPredicate<? super K> filter) {
        if (this.isEmpty()) return false;

        final int capL = this.capacity;
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        int remainingL = this.size;
        boolean result = false;
        for (int pos = -1; ++pos < capL && remainingL > 0;) {
            final K currKey;
            if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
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

    public void putAll(Map<? extends K, ? extends Long> m) {
        if (m == this || m.isEmpty()) return;
        if (m.size() >= this.remaining()) this.reserve(this.size + m.size() + 1);
        if (m instanceof ObjLongLinearProbingHashMap<?>) {
            final ObjLongLinearProbingHashMap<?> cast = (ObjLongLinearProbingHashMap<?>) m;
            final K[] keyL = (K[]) cast.keyTable;
            final int capL = cast.capacity;
            final long[] valueL = cast.valueTable;
            for (int pos = -1; ++pos < capL;) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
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

    public long getDefaultReturnValueRaw() {
        return this.defVal;
    }

    public long setDefaultReturnValue(long newDefault) {
        final long oldDef = this.defVal;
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

    public HashBehavior<K> getBehavior() {
        return this.hashBehavior;
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size < 1;
    }

    public ObjSet<K> keySet() {
        return new KeySet();
    }

    public LongCollection values() {
        return new ValueCollection();
    }

    public EntrySetExt<ObjLongMap.Entry<K>> entrySetRaw() {
        return new MapEntrySet();
    }

    public K[] keyTable() {
        return this.keyTable;
    }

    public long[] valueTable() {
        return this.valueTable;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        Arrays.fill(this.keyTable, ((K) NULL_SLOT));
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
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final K currKey;
            if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                result += Objects.hashCode(currKey) ^ Long.hashCode(valueL[pos]);
            }
        }

        if (this.withNullKey()) result += Objects.hashCode(keyL[capL]) ^ Long.hashCode(valueL[capL]);
        return result;
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof Map<?, ?>) {
            final Map<?, ?> castMap = (Map<?, ?>) o;
            if (castMap.size() != this.size()) return false;
            try {
                if (castMap instanceof ObjLongLinearProbingHashMap<?>) {
                    final ObjLongLinearProbingHashMap<?> cast = (ObjLongLinearProbingHashMap<?>) castMap;
                    if (this.withNullKey() != cast.withNullKey()) return false;
                    final K[] currKeyL = this.keyTable, srcKeyL = (K[]) cast.keyTable;
                    final long[] currValueL = this.valueTable, srcValueL = cast.valueTable;

                    final int srcCap = cast.capacity;
                    for (int srcPos = -1; ++srcPos < srcCap;) {
                        final K srcKey;
                        if ((srcKey = srcKeyL[srcPos]) != ((K) NULL_SLOT)) {
                            final int currPos = this.find(srcKey);
                            if (currPos < 0) return false;

                            final long currValue = currValueL[currPos], srcValue = srcValueL[srcPos];
                            if (srcValue != currValue) return false;
                        }
                    }
                    if (this.withNullKey()) return Objects.equals(currKeyL[this.capacity], srcKeyL[srcCap]) && currValueL[this.capacity] == srcValueL[srcCap];
                } else {
                    final long[] currValueL = this.valueTable;
                    for (Map.Entry<?, ?> entry : castMap.entrySet()) {
                        final K srcKey = (K) entry.getKey();
                        final Long srcValue = (Long) entry.getValue();
                        final int currPos = this.find(srcKey);
                        if (currPos < 0) return false;

                        final long currValue = currValueL[currPos];
                        if (srcValue == null && currValue != 0 || srcValue != null && srcValue != currValue) return false;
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
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final K currKey;
            if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append(currKey != this ? currKey : "(this Map)")
                        .append('=')
                        .append(valueL[pos]);
            }
        }

        if (this.withNullKey()) {
            final K currKey;
            if (sb.length() > 1) sb.append(',').append(' ');
            sb.append((currKey = keyL[capL]) != this ? currKey : "(this Map)")
                    .append('=')
                    .append(valueL[capL]);
        }
        sb.append('}');
        return sb.toString();
    }

    public Object clone() {
        ObjLongLinearProbingHashMap<K> result;
        try {
            result = (ObjLongLinearProbingHashMap<K>) super.clone();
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
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        for (int pos = -1; ++pos < capL;) {
            final K currKey;
            if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                out.writeObject(currKey);
                out.writeLong(valueL[pos]);
            }
        }

        if (this.withNullKey()) {
            out.writeObject(keyL[capL]);
            out.writeLong(valueL[capL]);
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
        final K[] keyL = this.keyTable = this.newKeyTable(fullCap);
        final long[] valueL = this.valueTable = this.newValueTable(fullCap);
        this.threshold = 0;

        final HashBehavior<K> behavior = this.hashBehavior;
        for (int i = this.size; i-- > 0;) {
            final K currKey = (K) in.readObject();
            final long currValue = in.readLong();
            int pos;
            if (behavior.equals(currKey, ((K) NULL_SLOT))) {
                if (this.withNullKey()) InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
                pos = this.capacity;
                this.threshold = ~0;
            } else {
                pos = behavior.hashing(currKey) & maskL;
                K findKey;
                while ((findKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    if (behavior.equals(currKey, findKey)) InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
                    pos = (pos + 1) & maskL;
                }
            }
            keyL[pos] = currKey;
            valueL[pos] = currValue;
        }
        this.calculateThreshold();
    }

    protected long[] prepareArray(long[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return this.newValueTable(sizeL);
        if (a.length > sizeL) a[sizeL] = 0;
        return a;
    }

    protected long[] valueToArray(long[] a) {
        if (this.isEmpty()) return a;

        int idx = 0;
        final int capL = this.capacity;
        final K[] keyL = this.keyTable;
        final long[] valueL = this.valueTable;
        for (int pos = 0; pos < capL; pos++) {
            if (keyL[pos] != ((K) NULL_SLOT)) a[idx++] = valueL[pos];
        }

        if (this.withNullKey()) a[idx] = valueL[capL];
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
        final K[] keyL = this.keyTable;
        for (int pos = 0; pos < capL;) {
            if (keyL[pos++] != ((K) NULL_SLOT)) a[idx++] = (T) function.apply(pos);
        }

        if (this.withNullKey()) a[idx] = (T) function.apply(capL);
        return a;
    }

    protected class Node implements ObjLongMap.Entry<K> {
        protected int pos;

        protected Node update(int pos) {
            this.pos = pos;
            return this;
        }

        protected Node() {}

        protected Node(int pos) {
            this.pos = pos;
        }

        public K getKey() {
            return ObjLongLinearProbingHashMap.this.keyTable[this.pos];
        }

        public long getValueRaw() {
            return ObjLongLinearProbingHashMap.this.valueTable[this.pos];
        }

        public long setValue(long newValue) {
            final int posL = this.pos;
            final long[] valueL = ObjLongLinearProbingHashMap.this.valueTable;
            final long oldValue = valueL[posL];
            valueL[posL] = newValue;
            return oldValue;
        }

        public String toString() {
            final int posL = this.pos;
            return ObjLongLinearProbingHashMap.this.keyTable[posL] + "=" + ObjLongLinearProbingHashMap.this.valueTable[posL];
        }

        public int hashCode() {
            final int posL = this.pos;
            return Objects.hashCode(ObjLongLinearProbingHashMap.this.keyTable[posL]) ^ Long.hashCode(ObjLongLinearProbingHashMap.this.valueTable[posL]);
        }

        public boolean equals(Object obj) {
            if (obj == this) return true;

            if (!(obj instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> cast = (Map.Entry<?, ?>) obj;
            final int posL = this.pos;
            return Objects.equals(ObjLongLinearProbingHashMap.this.keyTable[posL], cast.getKey())
                    && Objects.equals(ObjLongLinearProbingHashMap.this.valueTable[posL], cast.getValue());
        }
    }

    protected abstract class MapIterator<C> {
        protected int remaining = ObjLongLinearProbingHashMap.this.size;
        protected int posPre = -1;
        protected int pos = -1;

        public boolean hasNext() {
            return this.remaining > 0;
        }

        public int nextPos() {
            final int remainingL;
            if ((remainingL = this.remaining) < 1) throw new NoSuchElementException();

            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            if (remainingL == 1 && ObjLongLinearProbingHashMap.this.withNullKey()) {
                this.remaining = 0;
                return this.posPre = this.pos = capL;
            }

            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            for (int i = this.pos + 1; true; i++) {
                if (i >= capL) throw new ConcurrentModificationException();
                if (keyL[i] != ((K) NULL_SLOT)) {
                    this.remaining--;
                    return this.posPre = this.pos = i;
                }
            }
        }

        public void remove() {
            final int posPreL;
            if ((posPreL = this.posPre) < 0) throw new IllegalStateException();
            ObjLongLinearProbingHashMap.this.removeAt(ObjLongLinearProbingHashMap.this.keyTable, posPreL);
            this.pos--;
            this.posPre = -1;
        }

        protected abstract void consumerProxy(C action, K key, int pos);

        public void forEachRemaining(C action) {
            int remainingL;
            if ((remainingL = this.remaining) < 1) return;
            final boolean withNullKey = ObjLongLinearProbingHashMap.this.withNullKey();
            if (withNullKey) remainingL--;
            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            int i, findPre = this.posPre;
            for (i = this.pos + 1; i < capL && remainingL > 0; i++) {
                final K currKey;
                if ((currKey = keyL[i]) != ((K) NULL_SLOT)) {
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
            this.estSize = ObjLongLinearProbingHashMap.this.size;
            return this.limitCap = ObjLongLinearProbingHashMap.this.capacity;
        }

        protected abstract S splitProxy(int index, int limitCap, int estSize);

        public S trySplit() {
            final int newLimit = this.getLimitCap(), newIndex = this.index, midIndex = (newIndex + newLimit) >>> 1;
            return newIndex < midIndex ? this.splitProxy(newIndex, this.index = midIndex, this.estSize >>>= 1) : null;
        }

        protected abstract void consumerProxy(C action, K key, int pos);

        public boolean tryAdvance(C action) {
            final int currLimit = this.getLimitCap();

            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            int idxL;
            for (idxL = this.index; idxL < currLimit; idxL++) {
                final K currKey;
                if ((currKey = keyL[idxL]) != ((K) NULL_SLOT)) {
                    this.consumerProxy(action, currKey, idxL);
                    this.index = idxL + 1;
                    return true;
                }
            }
            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            if (idxL == currLimit && idxL == capL && ObjLongLinearProbingHashMap.this.withNullKey()) {
                this.consumerProxy(action, keyL[capL], capL);
                this.index = capL + 1;
                return true;
            }
            this.index = idxL;
            return false;
        }

        public void forEachRemaining(C action) {
            final int currLimit = this.getLimitCap();

            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            int idxL;
            for (idxL = this.index; idxL < currLimit; idxL++) {
                final K currKey;
                if ((currKey = keyL[idxL]) != ((K) NULL_SLOT)) this.consumerProxy(action, currKey, idxL);
            }
            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            if (idxL == currLimit && idxL == capL && ObjLongLinearProbingHashMap.this.withNullKey()) {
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
            return (this.limitCap < 0 || this.estSize == ObjLongLinearProbingHashMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class KeyIterator extends MapIterator<Consumer<? super K>> implements Iterator<K> {
        public K next() {
            return ObjLongLinearProbingHashMap.this.keyTable[this.nextPos()];
        }

        protected void consumerProxy(Consumer<? super K> action, K key, int pos) {
            action.accept(key);
        }
    }

    protected class ValueIterator extends MapIterator<LongConsumer> implements LongIterator {
        public long nextLong() {
            return ObjLongLinearProbingHashMap.this.valueTable[this.nextPos()];
        }

        protected void consumerProxy(LongConsumer action, K key, int pos) {
            action.accept(ObjLongLinearProbingHashMap.this.valueTable[pos]);
        }
    }

    protected class MapEntryIterator extends MapIterator<Consumer<? super ObjLongMap.Entry<K>>> implements Iterator<ObjLongMap.Entry<K>> {
        public ObjLongMap.Entry<K> next() {
            return new Node(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super Entry<K>> action, K key, int pos) {
            action.accept(new Node(pos));
        }
    }

    protected class MapEntryViewIterator extends MapIterator<Consumer<? super ObjLongMap.Entry<K>>> implements Iterator<ObjLongMap.Entry<K>> {
        protected final Node tmpEntry = new Node();

        public ObjLongMap.Entry<K> next() {
            return this.tmpEntry.update(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super Entry<K>> action, K key, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }
    }

    protected class KeySpliterator extends MapSpliterator<Consumer<? super K>, Spliterator<K>> implements Spliterator<K> {
        protected KeySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<K> splitProxy(int index, int limitCap, int estSize) {
            return new KeySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super K> action, K key, int pos) {
            action.accept(key);
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjLongLinearProbingHashMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT;
        }
    }

    protected class ValueSpliterator extends MapSpliterator<LongConsumer, LongSpliterator> implements LongSpliterator {
        protected ValueSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected LongSpliterator splitProxy(int index, int limitCap, int estSize) {
            return new ValueSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(LongConsumer action, K key, int pos) {
            action.accept(ObjLongLinearProbingHashMap.this.valueTable[pos]);
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjLongLinearProbingHashMap.this.size ? Spliterator.SIZED : 0) | Spliterator.NONNULL;
        }
    }

    protected class MapEntrySpliterator extends MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> implements Spliterator<ObjLongMap.Entry<K>> {
        protected MapEntrySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<ObjLongMap.Entry<K>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntrySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super ObjLongMap.Entry<K>> action, K key, int pos) {
            action.accept(new Node(pos));
        }
    }

    protected class MapEntryViewSpliterator extends MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> implements Spliterator<ObjLongMap.Entry<K>> {
        protected final Node tmpEntry = new Node();

        protected MapEntryViewSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<ObjLongMap.Entry<K>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntryViewSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super ObjLongMap.Entry<K>> action, K key, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }
    }

    protected class KeySet extends AbstractObjSet<K> {
        public void resize(int newCapacity) {
            ObjLongLinearProbingHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjLongLinearProbingHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return ObjLongLinearProbingHashMap.this.containsKey(o);
        }

        public boolean removeElement(Object o) {
            final HashBehavior<K> behavior = ObjLongLinearProbingHashMap.this.hashBehavior;
            if (behavior.equals(o, null)) {
                if (ObjLongLinearProbingHashMap.this.withNullKey()) {
                    ObjLongLinearProbingHashMap.this.removeNull(ObjLongLinearProbingHashMap.this.keyTable);
                    ObjLongLinearProbingHashMap.this.checkAutoShrink();
                    return true;
                }
                return false;
            }

            final int maskL = ObjLongLinearProbingHashMap.this.posMask;
            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            K currKey;
            for (int pos = behavior.hashing(o); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); pos++) {
                if (behavior.equals(o, currKey)) {
                    ObjLongLinearProbingHashMap.this.removeAndShift(keyL, pos);
                    ObjLongLinearProbingHashMap.this.checkAutoShrink();
                    return true;
                }
            }
            return false;
        }

        public void forEach(Consumer<? super K> action) {
            if (ObjLongLinearProbingHashMap.this.isEmpty()) return;

            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            K currKey;
            for (int pos = 0; pos < capL;) {
                if ((currKey = keyL[pos++]) != ((K) NULL_SLOT)) {
                    action.accept(currKey);
                }
            }

            if (ObjLongLinearProbingHashMap.this.withNullKey()) action.accept(keyL[capL]);
        }

        public boolean removeIf(@NotNull Predicate<? super K> filter) {
            return ObjLongLinearProbingHashMap.this.removeIf((l_t, l_u) -> filter.test(l_t));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjLongLinearProbingHashMap.this.removeIf((l_t, l_u) -> !c.contains(l_t));
        }

        public int capacity() {
            return ObjLongLinearProbingHashMap.this.capacity();
        }

        public int remaining() {
            return ObjLongLinearProbingHashMap.this.remaining();
        }

        public int size() {
            return ObjLongLinearProbingHashMap.this.size;
        }

        public Iterator<K> iterator() {
            return new KeyIterator();
        }

        public Spliterator<K> spliterator() {
            return new KeySpliterator(0, -1, 0);
        }

        public void clear() {
            ObjLongLinearProbingHashMap.this.clear();
        }
        
        public void clear(int newCapacity) {
            ObjLongLinearProbingHashMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjLongLinearProbingHashMap.this.slotToArray(new Object[ObjLongLinearProbingHashMap.this.size], pos -> ObjLongLinearProbingHashMap.this.keyTable[pos]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjLongLinearProbingHashMap.this.slotToArray(ObjLongLinearProbingHashMap.this.prepareArray(a), pos -> ObjLongLinearProbingHashMap.this.keyTable[pos]);
        }
    }

    protected class ValueCollection extends AbstractLongCollection {
        public void resize(int newCapacity) {
            ObjLongLinearProbingHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjLongLinearProbingHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(long o) {
            return ObjLongLinearProbingHashMap.this.containsValue(o);
        }

        public boolean removeElement(long o) {
            if (ObjLongLinearProbingHashMap.this.isEmpty()) return false;

            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            final long[] valueL = ObjLongLinearProbingHashMap.this.valueTable;
            for (int pos = -1; ++pos < capL;) {
                if (keyL[pos] != ((K) NULL_SLOT) && o == valueL[pos]) {
                    ObjLongLinearProbingHashMap.this.removeAndShift(keyL, pos);
                    ObjLongLinearProbingHashMap.this.checkAutoShrink();
                    return true;
                }
            }

            if (ObjLongLinearProbingHashMap.this.withNullKey() && o == valueL[capL]) {
                ObjLongLinearProbingHashMap.this.removeNull(keyL);
                ObjLongLinearProbingHashMap.this.checkAutoShrink();
                return true;
            }
            return false;
        }

        public void forEach(LongConsumer action) {
            if (ObjLongLinearProbingHashMap.this.isEmpty()) return;

            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            final long[] valueL = ObjLongLinearProbingHashMap.this.valueTable;
            for (int pos = -1; ++pos < capL;) {
                if (keyL[pos] != ((K) NULL_SLOT)) {
                    action.accept(valueL[pos]);
                }
            }

            if (ObjLongLinearProbingHashMap.this.withNullKey()) action.accept(valueL[capL]);
        }

        public boolean removeIf(@NotNull LongPredicate filter) {
            return ObjLongLinearProbingHashMap.this.removeIf((l_t, l_u) -> filter.test(l_u));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjLongLinearProbingHashMap.this.removeIf((l_t, l_u) -> !c.contains(l_u));
        }

        public int capacity() {
            return ObjLongLinearProbingHashMap.this.capacity();
        }

        public int remaining() {
            return ObjLongLinearProbingHashMap.this.remaining();
        }

        public int size() {
            return ObjLongLinearProbingHashMap.this.size;
        }

        public LongIterator iterator() {
            return new ValueIterator();
        }

        public LongSpliterator spliterator() {
            return new ValueSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjLongLinearProbingHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjLongLinearProbingHashMap.this.clear(newCapacity);
        }

        public long[] toArrayRaw() {
            return ObjLongLinearProbingHashMap.this.valueToArray(ObjLongLinearProbingHashMap.this.newValueTable(ObjLongLinearProbingHashMap.this.size));
        }

        public long[] toArray(long[] a) {
            return ObjLongLinearProbingHashMap.this.valueToArray(ObjLongLinearProbingHashMap.this.prepareArray(a));
        }

        @NotNull
        public Object[] toArray() {
            return ObjLongLinearProbingHashMap.this.slotToArray(new Object[ObjLongLinearProbingHashMap.this.size], pos -> ObjLongLinearProbingHashMap.this.valueTable[pos]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjLongLinearProbingHashMap.this.slotToArray(ObjLongLinearProbingHashMap.this.prepareArray(a), pos -> ObjLongLinearProbingHashMap.this.valueTable[pos]);
        }
    }

    protected class MapEntrySet extends AbstractObjSet<ObjLongMap.Entry<K>> implements EntrySetExt<ObjLongMap.Entry<K>> {
        protected final Node tmpEntry = new Node();

        public void resize(int newCapacity) {
            ObjLongLinearProbingHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjLongLinearProbingHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            final Object key = entryCast.getKey(), value = entryCast.getValue();
            if (!(value instanceof Long)) return false;
            final int pos = ObjLongLinearProbingHashMap.this.find(key);
            return pos > -1 && Objects.equals(value, ObjLongLinearProbingHashMap.this.valueTable[pos]);
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            return ObjLongLinearProbingHashMap.this.remove(entryCast.getKey(), entryCast.getValue());
        }

        protected void forEachProxy(Consumer<? super ObjLongMap.Entry<K>> action, IntFunction<ObjLongMap.Entry<K>> supplier) {
            if (ObjLongLinearProbingHashMap.this.isEmpty()) return;

            final int capL = ObjLongLinearProbingHashMap.this.capacity;
            final K[] keyL = ObjLongLinearProbingHashMap.this.keyTable;
            for (int pos = 0; pos < capL; pos++) {
                if (keyL[pos] != ((K) NULL_SLOT)) {
                    action.accept(supplier.apply(pos));
                }
            }

            if (ObjLongLinearProbingHashMap.this.withNullKey()) action.accept(supplier.apply(capL));
        }

        public void forEach(Consumer<? super ObjLongMap.Entry<K>> action) {
            this.forEachProxy(action, Node::new);
        }

        public void viewForEach(Consumer<? super ObjLongMap.Entry<K>> action) {
            this.forEachProxy(action, this.tmpEntry::update);
        }

        public int capacity() {
            return ObjLongLinearProbingHashMap.this.capacity();
        }

        public int remaining() {
            return ObjLongLinearProbingHashMap.this.remaining();
        }

        public int size() {
            return ObjLongLinearProbingHashMap.this.size;
        }

        public Iterator<ObjLongMap.Entry<K>> iterator() {
            return new MapEntryIterator();
        }

        public Spliterator<ObjLongMap.Entry<K>> spliterator() {
            return new MapEntrySpliterator(0, -1, 0);
        }

        public Iterator<ObjLongMap.Entry<K>> viewIterator() {
            return new MapEntryViewIterator();
        }

        public Spliterator<ObjLongMap.Entry<K>> viewSpliterator() {
            return new MapEntryViewSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjLongLinearProbingHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjLongLinearProbingHashMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjLongLinearProbingHashMap.this.slotToArray(new Object[ObjLongLinearProbingHashMap.this.size], Node::new);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjLongLinearProbingHashMap.this.slotToArray(ObjLongLinearProbingHashMap.this.prepareArray(a), Node::new);
        }
    }
}
