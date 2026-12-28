package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import io.github.shiozakanaptr.acext.api.collection.HashContainer;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjObjMap;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjSet;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.function.inttype.IntFunction;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.*;

/**
 * A {@link Map} implementation backed by a linear-probing open-addressing
 * hash table.
 *
 * <p>Compared with the regular (non-Lite) version, this implementation fixes
 * a set of otherwise customizable features internally to achieve the
 * theoretical minimum memory overhead for a single table. With pointer
 * compression enabled, the map itself occupies only 24 bytes, while still
 * offering sufficiently fast lookups.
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
 * @param <V> the type of mapped values
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"unchecked", "UnusedReturnValue", "unused", "NullableProblems", "RedundantCast"})
public class ObjObjLinearProbingLiteHashMap<K, V> implements ObjObjMap<K, V>, HashContainer<K>, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static Object NULL_SLOT = null;

    protected transient int posMask;
    protected transient int size = 0;
    protected transient Object[] table;

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param autoShrink when {@link #size()} falls below <b>1/4</b> of the current maximum capacity (as derived
     *                   from {@code loadFactor}) and {@link #capacity()} is greater than
     *                   {@link HashContainer#DEFAULT_INITIAL_CAPACITY},
     *                   {@link #shrink()} is called to release memory. However, it was never trigger if removes
     *                   by iterator. Defaults to {@code false}.
     */
    public ObjObjLinearProbingLiteHashMap(int initialCapacity, boolean autoShrink) {
        final int capacity = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(initialCapacity, 2))) << 1;
        this.posMask = capacity - 1;
        if (autoShrink) this.posMask |= 0x40000000;
        InternalCollectionUtil.checkHashLoadFactor(this.getLoadFactor(), 0.2f, 0.95f);

        this.table = new Object[capacity + 2];
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     */
    public ObjObjLinearProbingLiteHashMap(int initialCapacity) {
        this(initialCapacity, false);
    }

    public ObjObjLinearProbingLiteHashMap() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY);
    }

    public ObjObjLinearProbingLiteHashMap(final Map<? extends K, ? extends V> source) {
        this(Math.max(source.size(), 2), false);
        this.putAll(source);
    }

    public void resize(int newCapacity) {
        if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
        final int oldCap,
                minSize = InternalCollectionUtil.getHashTableCapacityHalf(this.size + 1, this.getLoadFactor()),
                newTargetCap = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))),
                newCap = Math.max(minSize, newTargetCap) << 1;
        if (newCap == (oldCap = this.getInternalCapacity())) return;

        final int newMask = newCap - 1, realMask = newMask & 0x3ffffffe, fullCap = newCap + 2;
        final Object[] newTable = new Object[fullCap], oldTable = this.table;

        if (this.size > 0) {
            final HashBehavior<K> behavior = this.getBehavior();
            for (int i = -2; (i += 2) < oldCap;) {
                final Object currKey;
                if ((currKey = oldTable[i]) != ((K) NULL_SLOT)) {
                    int pos = (behavior.hashing(currKey) << 1) & realMask;
                    while (newTable[pos] != ((K) NULL_SLOT)) {
                        pos = (pos + 2) & realMask;
                    }
                    newTable[pos] = currKey;
                    newTable[pos + 1] = oldTable[i + 1];
                }
            }
            if (this.withNullKey()) {
                newTable[newCap] = oldTable[oldCap];
                newTable[newCap + 1] = oldTable[oldCap + 1];
            }
        }

        this.posMask = newMask | (this.posMask & ~0x3fffffff);
        this.table = newTable;
    }

    public void reserve(int newMaxSize) {
        if (newMaxSize < 1) throw new IllegalArgumentException("Not a valid size: '" + newMaxSize + '\'');
        final int reqCap = InternalCollectionUtil.getHashTableCapacityHalf(newMaxSize + 1, this.getLoadFactor());
        if (reqCap > this.capacity()) this.resize(reqCap);
    }

    protected V removeNull(final Object[] tableL) {
        final int capL = this.getInternalCapacity(), valuePos;
        final V result = (V) tableL[valuePos = capL + 1];
        this.posMask &= ~0x80000000;
        tableL[capL] = ((K) NULL_SLOT);
        tableL[valuePos] = null;
        this.size--;
        return result;
    }

    protected V removeAndShift(final Object[] tableL, int currPos) {
        final int valuePos;
        final V result = (V) tableL[currPos + 1];

        final HashBehavior<K> behavior = this.getBehavior();
        final int maskL = this.posMask & 0x3ffffffe;
        int lastHole = -1;
        Object currKey;
        for (int holePos = currPos, nextPos = holePos, dist = 2; (currKey = tableL[nextPos = (nextPos + 2) & maskL]) != ((K) NULL_SLOT); dist += 2) {
            if (((nextPos - ((behavior.hashing(currKey) << 1) & maskL)) & maskL) >= dist) {
                tableL[holePos] = currKey;
                tableL[holePos + 1] = tableL[nextPos + 1];
                holePos = lastHole = nextPos;
                dist = 0;
            }
        }
        if (lastHole == -1) lastHole = currPos;
        tableL[lastHole] = ((K) NULL_SLOT);
        tableL[lastHole + 1] = null;
        this.size--;
        return result;
    }

    protected void removeAt(final Object[] tableL, int pos) {
        if (pos != this.getInternalCapacity()) this.removeAndShift(tableL, pos); else this.removeNull(tableL);
    }

    protected void checkExpand() {
        if (++this.size >= this.getThreshold()) this.resize(InternalCollectionUtil.expandHashArrayHalf(this.capacity()));
    }

    protected void checkAutoShrink() {
        if (this.isAutoShrink() && this.getInternalCapacity() > (HashContainer.DEFAULT_INITIAL_CAPACITY << 1)
                && this.size < this.getThreshold() >>> 2) {
            this.shrink();
        }
    }

    protected int find(final Object[] tableL, final Object key) {
        final HashBehavior<K> behavior = this.getBehavior();
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            final int result = this.getInternalCapacity();
            return this.withNullKey() ? result : ~result;
        }

        final int maskL = this.posMask & 0x3ffffffe;
        int pos = behavior.hashing(key) << 1;
        for (Object currKey; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) {
                return pos;
            }
        }
        return ~pos;
    }

    protected V insert(int pos, final K key, final V value) {
        final int realPos = ~pos;
        if (realPos == this.getInternalCapacity()) this.posMask |= 0x80000000;
        final Object[] tableL;
        (tableL = this.table)[realPos] = key;
        tableL[realPos + 1] = value;
        this.checkExpand();
        return value;
    }

    public V get(Object key) {
        final HashBehavior<K> behavior = this.getBehavior();
        if (behavior.equals(key, ((K) NULL_SLOT))) return this.withNullKey() ? (V) this.table[this.getInternalCapacity() + 1] : this.getDefaultReturnValue();

        final int maskL = this.posMask & 0x3ffffffe;
        final Object[] tableL = this.table;
        Object currKey;
        for (int pos = behavior.hashing(key) << 1; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) return (V) tableL[pos + 1];
        }
        return this.getDefaultReturnValue();
    }

    public V getOrDefault(Object key, V defaultValue) {
        final HashBehavior<K> behavior = this.getBehavior();
        if (behavior.equals(key, ((K) NULL_SLOT))) return this.withNullKey() ? (V) this.table[this.getInternalCapacity() + 1] : defaultValue;

        final int maskL = this.posMask & 0x3ffffffe;
        final Object[] tableL = this.table;
        Object currKey;
        for (int pos = behavior.hashing(key) << 1; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) return (V) tableL[pos + 1];
        }
        return defaultValue;
    }

    public V put(K key, V value) {
        final HashBehavior<K> behavior = this.getBehavior();
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            final Object[] tableL = this.table;
            final Object result;
            final int capL = this.getInternalCapacity();
            if (this.withNullKey()) {
                result = tableL[capL + 1];
            } else {
                result = this.getDefaultReturnValue();
                this.posMask |= 0x80000000;
                tableL[capL] = key;
                this.checkExpand();
            }
            tableL[capL + 1] = value;
            return (V) result;
        }

        final int maskL = this.posMask & 0x3ffffffe;
        final Object[] tableL = this.table;
        int pos = behavior.hashing(key) << 1;
        for (Object currKey; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) {
                final int valuePos;
                final Object oldValue = tableL[valuePos = pos + 1];
                tableL[valuePos] = value;
                return (V) oldValue;
            }
        }
        tableL[pos] = key;
        tableL[pos + 1] = value;
        this.checkExpand();
        return this.getDefaultReturnValue();
    }

    public V putIfAbsent(K key, V value) {
        final Object[] tableL;
        final int pos;
        if ((pos = this.find(tableL = this.table, key)) < 0) {
            this.insert(pos, key, value);
            return this.getDefaultReturnValue();
        }

        final int valuePos;
        final Object result;
        if ((result = tableL[valuePos = pos + 1]) != null) return (V) result;
        tableL[valuePos] = value;
        return null;
    }

    public V remove(Object key) {
        final HashBehavior<K> behavior = this.getBehavior();
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            if (this.withNullKey()) {
                final V result = this.removeNull(this.table);
                this.checkAutoShrink();
                return result;
            }
            return this.getDefaultReturnValue();
        }

        final int maskL = this.posMask & 0x3ffffffe;
        final Object[] tableL = this.table;
        Object currKey;
        for (int pos = behavior.hashing(key) << 1; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) {
                final V result = this.removeAndShift(tableL, pos);
                this.checkAutoShrink();
                return result;
            }
        }
        return this.getDefaultReturnValue();
    }

    public boolean remove(Object key, Object value) {
        final Object[] tableL;
        final int pos;
        if ((pos = this.find(tableL = this.table, key)) > -1 && Objects.equals(value, tableL[pos + 1])) {
            this.removeAt(tableL, pos);
            this.checkAutoShrink();
            return true;
        }
        return false;
    }

    public V replace(K key, V value) {
        final HashBehavior<K> behavior = this.getBehavior();
        if (behavior.equals(key, ((K) NULL_SLOT))) {
            if (this.withNullKey()) {
                final int valuePos;
                final Object[] tableL;
                final Object result = (tableL = this.table)[valuePos = this.getInternalCapacity() + 1];
                tableL[valuePos] = value;
                return (V) result;
            }
            return this.getDefaultReturnValue();
        }

        final int maskL = this.posMask & 0x3ffffffe;
        final Object[] tableL = this.table;
        Object currKey;
        for (int pos = behavior.hashing(key) << 1; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) {
                final int valuePos;
                final Object result = tableL[valuePos = pos + 1];
                tableL[valuePos] = value;
                return (V) result;
            }
        }
        return this.getDefaultReturnValue();
    }

    public boolean replace(K key, V oldValue, V newValue) {
        final int pos, valuePos;
        final Object[] tableL;
        if ((pos = this.find(tableL = this.table, key)) > -1 && Objects.equals(oldValue, tableL[valuePos = pos + 1])) {
            tableL[valuePos] = newValue;
            return true;
        }
        return false;
    }

    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        final int pos;
        final Object[] tableL;
        final Object currValue;
        if ((pos = this.find(tableL = this.table, key)) > -1 && (currValue = tableL[pos + 1]) != null) return (V) currValue;

        final V newValue = mappingFunction.apply(key);
        if (newValue != null) return pos < 0 ? this.insert(pos, key, newValue) : (V) (tableL[pos + 1] = newValue);
        return this.getDefaultReturnValue();
    }

    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        final int pos;
        final Object[] tableL;
        if ((pos = this.find(tableL = this.table, key)) < 0 || tableL[pos + 1] == null) return this.getDefaultReturnValue();

        final int valuePos;
        final V newValue = remappingFunction.apply(key, (V) tableL[valuePos = pos + 1]);
        if (newValue != null) return (V) (tableL[valuePos] = newValue);
        this.removeAt(tableL, pos);
        this.checkAutoShrink();
        return this.getDefaultReturnValue();
    }

    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        final int pos;
        final Object[] tableL;
        final V newValue = remappingFunction.apply(key, (pos = this.find(tableL = this.table, key)) < 0 ? this.getDefaultReturnValue() : (V) tableL[pos + 1]);
        if (newValue != null) return pos < 0 ? this.insert(pos, key, newValue) : (V) (tableL[pos + 1] = newValue);

        if (pos > -1) {
            this.removeAt(tableL, pos);
            this.checkAutoShrink();
        }
        return this.getDefaultReturnValue();
    }

    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        final int pos;
        final Object[] tableL;
        if ((pos = this.find(tableL = this.table, key)) < 0) return this.insert(pos, key, value);

        final int valuePos;
        final V oldValue;
        final V newValue = (oldValue = (V) tableL[valuePos = pos + 1]) != null ? remappingFunction.apply(oldValue, value) : value;
        if (newValue != null) {
            return (V) (tableL[valuePos] = newValue);
        }
        this.removeAt(tableL, pos);
        this.checkAutoShrink();
        return this.getDefaultReturnValue();
    }

    public V update(K key, Function<? super V, ? extends V> updateFunction) {
        final int pos;
        final Object[] tableL;
        final V newValue = updateFunction.apply((pos = this.find(tableL = this.table, key)) < 0 ? this.getDefaultReturnValue() : (V) tableL[pos + 1]);
        return pos < 0 ? this.insert(pos, key, newValue) : (V) (tableL[pos + 1] = newValue);
    }

    public V remapping(K key, BiFunction<? super K, ? super V, ? extends K> remappingFunction, BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        final int pos;
        final Object[] tableL;
        if ((pos = this.find(tableL = this.table, key)) < 0) return this.getDefaultReturnValue();

        final V currValue;
        final K newKey = remappingFunction.apply(key, currValue = (V) tableL[pos + 1]);
        final boolean sameKey = this.getBehavior().equals(newKey, key);

        if (newKey == null || !sameKey) {
            this.removeAt(tableL, pos);
            this.checkAutoShrink();
        }
        if (newKey == null) return this.getDefaultReturnValue();
        if (sameKey) return currValue;

        final Object[] newTableL;
        final int newPos;
        if ((newPos = this.find(newTableL = this.table, newKey)) < 0) return this.insert(newPos, newKey, currValue);

        final int newValuePos;
        final V newValue = mergeFunction.apply((V) newTableL[newValuePos = newPos + 1], currValue);
        if (newValue != null) return (V) (newTableL[newValuePos] = newValue);
        this.removeAt(newTableL, newPos);
        this.checkAutoShrink();
        return this.getDefaultReturnValue();
    }

    public void swap(Map<K, V> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof ObjObjLinearProbingLiteHashMap<?, ?>) {
            final ObjObjLinearProbingLiteHashMap<K, V> src = (ObjObjLinearProbingLiteHashMap<K, V>) source;
            if (this.getLoadFactor() == src.getLoadFactor()) {
                final int currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask;
                final Object[] currTable = this.table, srcTable = src.table;

                src.size = currSize;
                src.posMask = currMask;
                src.table = currTable;
                this.size = srcSize;
                this.posMask = srcMask;
                this.table = srcTable;
                return;
            }
        }
        if (this.isEmpty()) {
            this.putAll(source);
            source.clear();
        } else {
            final Object[] oldTableL, tableL = Arrays.copyOf(oldTableL = this.table, oldTableL.length);
            final int capL = this.getInternalCapacity();

            this.clear();
            this.putAll(source);
            source.clear();
            for (int pos = -2; (pos += 2) < capL;) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    source.put((K) currKey, (V) tableL[pos + 1]);
                }
            }

            if (this.withNullKey()) source.put((K) tableL[capL], (V) tableL[capL + 1]);
        }
    }

    public boolean swapAt(K from, K to) {
        final Object[] tableL;
        final int posA = this.find(tableL = this.table,from);
        if (posA < 0) return false;
        final int posB = this.find(tableL, to);
        if (posB < 0) return false;

        final int valueAPos, valueBPos;
        final V tmpValue = (V) tableL[valueAPos = posA + 1];
        tableL[valueAPos] = tableL[valueBPos = posB + 1];
        tableL[valueBPos] = tmpValue;
        return true;
    }

    public boolean containsKey(Object key) {
        final HashBehavior<K> behavior = this.getBehavior();
        if (behavior.equals(key, ((K) NULL_SLOT))) return this.withNullKey();

        final int maskL = this.posMask & 0x3ffffffe;
        final Object[] tableL = this.table;
        Object currKey;
        for (int pos = behavior.hashing(key) << 1; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) return true;
        }
        return false;
    }

    public boolean containsValue(Object value) {
        if (this.isEmpty()) return false;

        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = -2; (pos += 2) < capL;) {
            if (tableL[pos] != ((K) NULL_SLOT) && Objects.equals(value, tableL[pos + 1])) return true;
        }

        return this.withNullKey() && Objects.equals(value, tableL[capL + 1]);
    }

    public void forEach(BiConsumer<? super K, ? super V> action) {
        if (this.isEmpty()) return;

        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKey;
            if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                action.accept((K) currKey, (V) tableL[pos + 1]);
            }
        }

        if (this.withNullKey()) action.accept((K) tableL[capL], (V) tableL[capL + 1]);
    }

    public boolean forEachStill(@NotNull BiPredicate<? super K, ? super V> action) {
        if (this.isEmpty()) return false;

        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKey;
            if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                if (action.test((K) currKey, (V) tableL[pos + 1])) return true;
            }
        }

        return this.withNullKey() && action.test((K) tableL[capL], (V) tableL[capL + 1]);
    }

    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        if (this.isEmpty()) return;

        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKey;
            if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                final int valuePos;
                tableL[valuePos = pos + 1] = function.apply((K) currKey, (V) tableL[valuePos]);
            }
        }

        if (this.withNullKey()) {
            final int valuePos;
            tableL[valuePos = capL + 1] = function.apply((K) tableL[capL], (V) tableL[valuePos]);
        }
    }

    public boolean removeIf(@NotNull BiPredicate<? super K, ? super V> filter) {
        if (this.isEmpty()) return false;

        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        int remainingL = this.size;
        boolean result = false;
        for (int pos = -2; (pos += 2) < capL && remainingL > 0;) {
            final Object currKey;
            if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                remainingL--;
                if (filter.test((K) currKey, (V) tableL[pos + 1])) {
                    this.removeAndShift(tableL, pos);
                    result = true;
                }
            }
        }

        if (this.withNullKey() && filter.test((K) tableL[capL], (V) tableL[capL + 1])) {
            this.removeNull(tableL);
            result = true;
        }
        this.checkAutoShrink();
        return result;
    }

    public void putAll(Map<? extends K, ? extends V> m) {
        if (m == this || m.isEmpty()) return;
        if (m.size() >= this.remaining()) this.reserve(this.size + m.size() + 1);
        if (m instanceof ObjObjLinearProbingLiteHashMap<?, ?>) {
            final ObjObjLinearProbingLiteHashMap<?, ?> cast = (ObjObjLinearProbingLiteHashMap<?, ?>) m;
            final Object[] tableL = this.table;
            final int capL = this.getInternalCapacity();
            for (int pos = -2; (pos += 2) < capL;) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    this.put((K) currKey, (V) tableL[pos + 1]);
                }
            }

            if (cast.withNullKey()) this.put((K) tableL[capL], (V) tableL[capL + 1]);
        } else m.forEach(this::put);
    }

    public boolean isAutoShrink() {
        return (this.posMask & 0x40000000) != 0;
    }

    public boolean withNullKey() {
        return (this.posMask & 0x80000000) != 0;
    }

    public int getInternalCapacity() {
        return (this.posMask & 0x3fffffff) + 1;
    }

    public int getThreshold() {
        return InternalCollectionUtil.getHashTableThresholdHalf(this.capacity(), this.getLoadFactor(), true);
    }

    public V getDefaultReturnValue() {
        return null;
    }

    public V setDefaultReturnValue(V newDefault) {
        throw new UnsupportedOperationException();
    }

    public int capacity() {
        return this.getInternalCapacity() >>> 1;
    }

    public int remaining() {
        return this.getThreshold() - this.size;
    }

    public float getLoadFactor() {
        return 0.75f;
    }

    public HashBehavior<K> getBehavior() {
        return HashBehaviorFactory.fibonacci();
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

    public ObjCollection<V> values() {
        return new ValueCollection();
    }

    public EntrySetExt<Entry<K, V>> entrySetRaw() {
        return new MapEntrySet();
    }

    public Object[] table() {
        return this.table;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        Arrays.fill(this.table, ((K) NULL_SLOT));
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final int newCap = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))) << 1;
        if (newCap == this.getInternalCapacity()) {
            this.clear();
        } else {
            this.posMask = (newCap - 1) | (this.posMask & ~0x3fffffff);
            this.size = 0;
            this.table = new Object[newCap + 2];
        }
    }

    public int hashCode() {
        if (this.isEmpty()) return 0;

        int result = 0;
        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKey;
            if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                result += Objects.hashCode(currKey) ^ Objects.hashCode(tableL[pos + 1]);
            }
        }

        if (this.withNullKey()) result += Objects.hashCode(tableL[capL]) ^ Objects.hashCode(tableL[capL + 1]);
        return result;
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof Map<?, ?>) {
            final Map<?, ?> castMap = (Map<?, ?>) o;
            if (castMap.size() != this.size()) return false;
            try {
                if (castMap instanceof ObjObjLinearProbingLiteHashMap<?, ?>) {
                    final ObjObjLinearProbingLiteHashMap<?, ?> cast = (ObjObjLinearProbingLiteHashMap<?, ?>) castMap;
                    if (this.withNullKey() != cast.withNullKey()) return false;
                    final Object[] currTableL = this.table, srcTableL = (K[]) cast.table;

                    final int currCap = this.getInternalCapacity(), srcCap = cast.getInternalCapacity();
                    for (int srcPos = -2; (srcPos += 2) < srcCap;) {
                        final Object srcKey;
                        if ((srcKey = srcTableL[srcPos]) != ((K) NULL_SLOT)) {
                            final int currPos = this.find(currTableL, srcKey);
                            if (currPos < 0) return false;

                            if (!Objects.equals(srcTableL[srcPos + 1], currTableL[currPos + 1])) return false;
                        }
                    }
                    if (this.withNullKey()) return Objects.equals(currTableL[currCap], srcTableL[srcCap]) && Objects.equals(currTableL[currCap + 1], srcTableL[srcCap + 1]);
                } else {
                    final Object[] currTableL = this.table;
                    for (Map.Entry<?, ?> entry : castMap.entrySet()) {
                        final K srcKey = (K) entry.getKey();
                        final V srcValue = (V) entry.getValue();
                        final int currPos = this.find(currTableL, srcKey);
                        if (currPos < 0) return false;

                        if (!Objects.equals(srcValue, currTableL[currPos + 1])) return false;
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
        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKey;
            if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                final Object currValue;
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append(currKey != this ? currKey : "(this Map)")
                        .append('=')
                        .append((currValue = tableL[pos + 1]) != this ? currValue : "(this Map)");
            }
        }

        if (this.withNullKey()) {
            final Object currKey;
            if (sb.length() > 1) sb.append(',').append(' ');
            sb.append((currKey = tableL[capL]) != this ? currKey : "(this Map)")
                    .append('=')
                    .append(tableL[capL + 1]);
        }
        sb.append('}');
        return sb.toString();
    }

    public Object clone() {
        ObjObjLinearProbingLiteHashMap<K, V> result;
        try {
            result = (ObjObjLinearProbingLiteHashMap<K, V>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        result.table = this.table.clone();
        return result;
    }

    private void writeObject(java.io.ObjectOutputStream out) throws IOException {
        if (this.isEmpty()) return;

        out.writeInt(this.isAutoShrink() ? ~this.size : this.size);

        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKey;
            if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                out.writeObject(currKey);
                out.writeObject(tableL[pos + 1]);
            }
        }

        if (this.withNullKey()) {
            out.writeObject(tableL[capL]);
            out.writeObject(tableL[capL + 1]);
        }
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        final int rawSize = in.readInt(), realSize = this.size = rawSize < 0 ? ~rawSize : rawSize;
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.getBehavior());
        InternalCollectionUtil.SerialCheck.ioCheckHashLoadFactor(this.getLoadFactor(), 0.2f, 0.95f);
        InternalCollectionUtil.SerialCheck.ioCheckSize(realSize, 0, HashContainer.MAXIMUM_HALF_CAPACITY);
        final int capacity = InternalCollectionUtil.SerialCheck.ioGetHashTableCapacity(realSize, this.getLoadFactor(), HashContainer.MAXIMUM_HALF_CAPACITY) << 1,
                maskL = (this.posMask = capacity - 1) & 0x3ffffffe,
                fullCap = capacity + 2;
        if (rawSize < 0) this.posMask |= 0x40000000;
        final Object[] tableL = this.table = new Object[fullCap];

        final HashBehavior<K> behavior = this.getBehavior();
        for (int i = realSize; i-- > 0;) {
            final K currKey = (K) in.readObject();
            final V currValue = (V) in.readObject();
            int pos;
            if (behavior.equals(currKey, ((K) NULL_SLOT))) {
                if (this.withNullKey()) InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
                pos = this.getInternalCapacity();
                this.posMask |= 0x80000000;
            } else {
                pos = (behavior.hashing(currKey) << 1) & maskL;
                Object findKey;
                while ((findKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    if (behavior.equals(currKey, (K) findKey)) InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
                    pos = (pos + 2) & maskL;
                }
            }
            tableL[pos] = currKey;
            tableL[pos + 1] = currValue;
        }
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
        final Object[] tableL = this.table;
        final int capL = this.getInternalCapacity();
        for (int pos = 0; pos < capL;) {
            if (tableL[pos += 2] != ((K) NULL_SLOT)) a[idx++] = (T) function.apply(pos);
        }

        if (this.withNullKey()) a[idx] = (T) function.apply(capL);
        return a;
    }

    protected class Node implements Entry<K, V> {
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
            return (K) ObjObjLinearProbingLiteHashMap.this.table[this.pos];
        }

        public V getValue() {
            return (V) ObjObjLinearProbingLiteHashMap.this.table[this.pos + 1];
        }

        public V setValue(V newValue) {
            final int posL = this.pos + 1;
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            final Object oldValue = tableL[posL];
            tableL[posL] = newValue;
            return (V) oldValue;
        }

        public String toString() {
            final int posL = this.pos;
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            return tableL[posL] + "=" + tableL[posL + 1];
        }

        public int hashCode() {
            final int posL = this.pos;
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            return Objects.hashCode(tableL[posL]) ^ Objects.hashCode(tableL[posL + 1]);
        }

        public boolean equals(Object obj) {
            if (obj == this) return true;

            if (!(obj instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> cast = (Map.Entry<?, ?>) obj;
            final int posL = this.pos;
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            return Objects.equals(tableL[posL], cast.getKey())
                    && Objects.equals(tableL[posL + 1], cast.getValue());
        }
    }

    protected abstract class MapIterator<C> {
        protected int remaining = ObjObjLinearProbingLiteHashMap.this.size;
        protected int posPre = -1;
        protected int pos = -1;

        public boolean hasNext() {
            return this.remaining > 0;
        }

        public int nextPos() {
            final int remainingL;
            if ((remainingL = this.remaining) < 1) throw new NoSuchElementException();

            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            if (remainingL == 1 && ObjObjLinearProbingLiteHashMap.this.withNullKey()) {
                this.remaining = 0;
                return this.posPre = this.pos = capL;
            }

            final Object[] keyL = ObjObjLinearProbingLiteHashMap.this.table;
            for (int i = this.pos + 2; true; i += 2) {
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
            ObjObjLinearProbingLiteHashMap.this.removeAt(ObjObjLinearProbingLiteHashMap.this.table, posPreL);
            this.pos--;
            this.posPre = -1;
        }

        protected abstract void consumerProxy(C action, K key, int pos);

        public void forEachRemaining(C action) {
            int remainingL;
            if ((remainingL = this.remaining) < 1) return;
            final boolean withNullKey = ObjObjLinearProbingLiteHashMap.this.withNullKey();
            if (withNullKey) remainingL--;
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            int i, findPre = this.posPre;
            for (i = this.pos + 2; i < capL && remainingL > 0; i += 2) {
                final Object currKey;
                if ((currKey = tableL[i]) != ((K) NULL_SLOT)) {
                    remainingL--;
                    this.consumerProxy(action, (K) currKey, findPre = i);
                }
            }
            if (withNullKey) {
                findPre = capL;
                this.consumerProxy(action, (K) tableL[capL], capL);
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
            this.estSize = ObjObjLinearProbingLiteHashMap.this.size;
            return this.limitCap = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
        }

        protected abstract S splitProxy(int index, int limitCap, int estSize);

        public S trySplit() {
            final int newLimit = this.getLimitCap() >>> 1, newIndex = this.index, midIndex = (newIndex + newLimit) >>> 1;
            return newIndex < midIndex ? this.splitProxy(newIndex, (this.index = midIndex) << 1, this.estSize >>>= 1) : null;
        }

        protected abstract void consumerProxy(C action, K key, int pos);

        public boolean tryAdvance(C action) {
            final int currLimit = this.getLimitCap();

            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            int idxL;
            for (idxL = this.index << 1; idxL < currLimit; idxL += 2) {
                final Object currKey;
                if ((currKey = tableL[idxL]) != ((K) NULL_SLOT)) {
                    this.consumerProxy(action, (K) currKey, idxL);
                    this.index = (idxL + 2) >>> 1;
                    return true;
                }
            }
            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            if (idxL == currLimit && idxL == capL && ObjObjLinearProbingLiteHashMap.this.withNullKey()) {
                this.consumerProxy(action, (K) tableL[capL], capL);
                this.index = (capL + 2) >>> 1;
                return true;
            }
            this.index = idxL >>> 1;
            return false;
        }

        public void forEachRemaining(C action) {
            final int currLimit = this.getLimitCap();

            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            int idxL;
            for (idxL = this.index << 1; idxL < currLimit; idxL += 2) {
                final Object currKey;
                if ((currKey = tableL[idxL]) != ((K) NULL_SLOT)) this.consumerProxy(action, (K) currKey, idxL);
            }
            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            if (idxL == currLimit && idxL == capL && ObjObjLinearProbingLiteHashMap.this.withNullKey()) {
                this.consumerProxy(action, (K) tableL[capL], capL);
                idxL = capL + 2;
            }
            this.index = idxL >>> 1;
        }

        public long estimateSize() {
            this.getLimitCap();
            return this.estSize;
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjLinearProbingLiteHashMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT;
        }
    }

    protected class KeyIterator extends MapIterator<Consumer<? super K>> implements Iterator<K> {
        public K next() {
            return (K) ObjObjLinearProbingLiteHashMap.this.table[this.nextPos()];
        }

        protected void consumerProxy(Consumer<? super K> action, K key, int pos) {
            action.accept(key);
        }
    }

    protected class ValueIterator extends MapIterator<Consumer<? super V>> implements Iterator<V> {
        public V next() {
            return (V) ObjObjLinearProbingLiteHashMap.this.table[this.nextPos() + 1];
        }

        protected void consumerProxy(Consumer<? super V> action, K key, int pos) {
            action.accept((V) ObjObjLinearProbingLiteHashMap.this.table[pos + 1]);
        }
    }

    protected class MapEntryIterator extends MapIterator<Consumer<? super Entry<K, V>>> implements Iterator<Entry<K, V>> {
        public Entry<K, V> next() {
            return new Node(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super Entry<K, V>> action, K key, int pos) {
            action.accept(new Node(pos));
        }
    }

    protected class MapEntryViewIterator extends MapIterator<Consumer<? super Entry<K, V>>> implements Iterator<Entry<K, V>> {
        protected final Node tmpEntry = new Node();

        public Entry<K, V> next() {
            return this.tmpEntry.update(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super Entry<K, V>> action, K key, int pos) {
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
    }

    protected class ValueSpliterator extends MapSpliterator<Consumer<? super V>, Spliterator<V>> implements Spliterator<V> {
        protected ValueSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<V> splitProxy(int index, int limitCap, int estSize) {
            return new ValueSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super V> action, K key, int pos) {
            action.accept((V) ObjObjLinearProbingLiteHashMap.this.table[pos + 1]);
        }

        public int characteristics() {
            return this.limitCap < 0 || this.estSize == ObjObjLinearProbingLiteHashMap.this.size ? Spliterator.SIZED : 0;
        }
    }

    protected class MapEntrySpliterator extends MapSpliterator<Consumer<? super Entry<K, V>>, Spliterator<Entry<K, V>>> implements Spliterator<Entry<K, V>> {
        protected MapEntrySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<Entry<K, V>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntrySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super Entry<K, V>> action, K key, int pos) {
            action.accept(new Node(pos));
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjLinearProbingLiteHashMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class MapEntryViewSpliterator extends MapSpliterator<Consumer<? super Entry<K, V>>, Spliterator<Entry<K, V>>> implements Spliterator<Entry<K, V>> {
        protected final Node tmpEntry = new Node();

        protected MapEntryViewSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<Entry<K, V>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntryViewSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super Entry<K, V>> action, K key, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjLinearProbingLiteHashMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class KeySet extends AbstractObjSet<K> {
        public void resize(int newCapacity) {
            ObjObjLinearProbingLiteHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLinearProbingLiteHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return ObjObjLinearProbingLiteHashMap.this.containsKey(o);
        }

        public boolean removeElement(Object o) {
            final HashBehavior<K> behavior = ObjObjLinearProbingLiteHashMap.this.getBehavior();
            if (behavior.equals(o, ((K) NULL_SLOT))) {
                if (ObjObjLinearProbingLiteHashMap.this.withNullKey()) {
                    ObjObjLinearProbingLiteHashMap.this.removeNull(ObjObjLinearProbingLiteHashMap.this.table);
                    ObjObjLinearProbingLiteHashMap.this.checkAutoShrink();
                    return true;
                }
                return false;
            }

            final int maskL = ObjObjLinearProbingLiteHashMap.this.posMask & 0x3ffffffe;
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            Object currKey;
            for (int pos = behavior.hashing(o) << 1; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
                if (behavior.equals(o, (K) currKey)) {
                    ObjObjLinearProbingLiteHashMap.this.removeAndShift(tableL, pos);
                    ObjObjLinearProbingLiteHashMap.this.checkAutoShrink();
                    return true;
                }
            }
            return false;
        }

        public void forEach(Consumer<? super K> action) {
            if (ObjObjLinearProbingLiteHashMap.this.isEmpty()) return;

            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            Object currKey;
            for (int pos = 0; pos < capL;) {
                if ((currKey = tableL[pos += 2]) != ((K) NULL_SLOT)) {
                    action.accept((K) currKey);
                }
            }

            if (ObjObjLinearProbingLiteHashMap.this.withNullKey()) {
                action.accept((K) tableL[capL]);
            }
        }

        public boolean removeIf(@NotNull Predicate<? super K> filter) {
            return ObjObjLinearProbingLiteHashMap.this.removeIf((l_t, l_u) -> filter.test(l_t));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjLinearProbingLiteHashMap.this.removeIf((l_t, l_u) -> !c.contains(l_t));
        }

        public int capacity() {
            return ObjObjLinearProbingLiteHashMap.this.capacity();
        }

        public int remaining() {
            return ObjObjLinearProbingLiteHashMap.this.remaining();
        }

        public int size() {
            return ObjObjLinearProbingLiteHashMap.this.size;
        }

        public Iterator<K> iterator() {
            return new KeyIterator();
        }

        public Spliterator<K> spliterator() {
            return new KeySpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjLinearProbingLiteHashMap.this.clear();
        }
        
        public void clear(int newCapacity) {
            ObjObjLinearProbingLiteHashMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLinearProbingLiteHashMap.this.slotToArray(new Object[ObjObjLinearProbingLiteHashMap.this.size], pos -> ObjObjLinearProbingLiteHashMap.this.table[pos]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLinearProbingLiteHashMap.this.slotToArray(ObjObjLinearProbingLiteHashMap.this.prepareArray(a), pos -> ObjObjLinearProbingLiteHashMap.this.table[pos]);
        }
    }

    protected class ValueCollection extends AbstractObjCollection<V> {
        public void resize(int newCapacity) {
            ObjObjLinearProbingLiteHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLinearProbingLiteHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return ObjObjLinearProbingLiteHashMap.this.containsValue(o);
        }

        public boolean removeElement(Object o) {
            if (ObjObjLinearProbingLiteHashMap.this.isEmpty()) return false;

            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            for (int pos = -2; (pos += 2) < capL;) {
                if (tableL[pos] != ((K) NULL_SLOT) && Objects.equals(o, tableL[pos + 1])) {
                    ObjObjLinearProbingLiteHashMap.this.removeAndShift(tableL, pos);
                    ObjObjLinearProbingLiteHashMap.this.checkAutoShrink();
                    return true;
                }
            }

            if (ObjObjLinearProbingLiteHashMap.this.withNullKey() && Objects.equals(o, tableL[capL + 1])) {
                ObjObjLinearProbingLiteHashMap.this.removeNull(tableL);
                ObjObjLinearProbingLiteHashMap.this.checkAutoShrink();
                return true;
            }
            return false;
        }

        public void forEach(Consumer<? super V> action) {
            if (ObjObjLinearProbingLiteHashMap.this.isEmpty()) return;

            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            for (int pos = -2; (pos += 2) < capL;) {
                if (tableL[pos] != ((K) NULL_SLOT)) {
                    action.accept((V) tableL[pos + 1]);
                }
            }

            if (ObjObjLinearProbingLiteHashMap.this.withNullKey()) action.accept((V) tableL[capL + 1]);
        }

        public boolean removeIf(@NotNull Predicate<? super V> filter) {
            return ObjObjLinearProbingLiteHashMap.this.removeIf((l_t, l_u) -> filter.test(l_u));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjLinearProbingLiteHashMap.this.removeIf((l_t, l_u) -> !c.contains(l_u));
        }

        public int capacity() {
            return ObjObjLinearProbingLiteHashMap.this.capacity();
        }

        public int remaining() {
            return ObjObjLinearProbingLiteHashMap.this.remaining();
        }

        public int size() {
            return ObjObjLinearProbingLiteHashMap.this.size;
        }

        public Iterator<V> iterator() {
            return new ValueIterator();
        }

        public Spliterator<V> spliterator() {
            return new ValueSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjLinearProbingLiteHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLinearProbingLiteHashMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLinearProbingLiteHashMap.this.slotToArray(new Object[ObjObjLinearProbingLiteHashMap.this.size], pos -> ObjObjLinearProbingLiteHashMap.this.table[pos + 1]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLinearProbingLiteHashMap.this.slotToArray(ObjObjLinearProbingLiteHashMap.this.prepareArray(a), pos -> ObjObjLinearProbingLiteHashMap.this.table[pos + 1]);
        }
    }

    protected class MapEntrySet extends AbstractObjSet<Entry<K, V>> implements EntrySetExt<Entry<K, V>> {
        protected final Node tmpEntry = new Node();

        public void resize(int newCapacity) {
            ObjObjLinearProbingLiteHashMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLinearProbingLiteHashMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            final Object key = entryCast.getKey(), value = entryCast.getValue();
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            final int pos = ObjObjLinearProbingLiteHashMap.this.find(tableL, key);
            return pos > -1 && Objects.equals(value, tableL[pos + 1]);
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            return ObjObjLinearProbingLiteHashMap.this.remove(entryCast.getKey(), entryCast.getValue());
        }

        protected void forEachProxy(Consumer<? super Entry<K,V>> action, IntFunction<Entry<K,V>> supplier) {
            if (ObjObjLinearProbingLiteHashMap.this.isEmpty()) return;

            final int capL = ObjObjLinearProbingLiteHashMap.this.getInternalCapacity();
            final Object[] tableL = ObjObjLinearProbingLiteHashMap.this.table;
            for (int pos = -2; (pos += 2) < capL;) {
                if (tableL[pos] != ((K) NULL_SLOT)) {
                    action.accept(supplier.apply(pos));
                }
            }

            if (ObjObjLinearProbingLiteHashMap.this.withNullKey()) action.accept(supplier.apply(capL));
        }

        public void forEach(Consumer<? super Entry<K,V>> action) {
            this.forEachProxy(action, Node::new);
        }

        public void viewForEach(Consumer<? super Entry<K,V>> action) {
            this.forEachProxy(action, this.tmpEntry::update);
        }

        public int capacity() {
            return ObjObjLinearProbingLiteHashMap.this.capacity();
        }

        public int remaining() {
            return ObjObjLinearProbingLiteHashMap.this.remaining();
        }

        public int size() {
            return ObjObjLinearProbingLiteHashMap.this.size;
        }

        public Iterator<Entry<K, V>> iterator() {
            return new MapEntryIterator();
        }

        public Spliterator<Entry<K, V>> spliterator() {
            return new MapEntrySpliterator(0, -1, 0);
        }

        public Iterator<Entry<K, V>> viewIterator() {
            return new MapEntryViewIterator();
        }

        public Spliterator<Entry<K, V>> viewSpliterator() {
            return new MapEntryViewSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjLinearProbingLiteHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLinearProbingLiteHashMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLinearProbingLiteHashMap.this.slotToArray(new Object[ObjObjLinearProbingLiteHashMap.this.size], Node::new);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLinearProbingLiteHashMap.this.slotToArray(ObjObjLinearProbingLiteHashMap.this.prepareArray(a), Node::new);
        }
    }
}
