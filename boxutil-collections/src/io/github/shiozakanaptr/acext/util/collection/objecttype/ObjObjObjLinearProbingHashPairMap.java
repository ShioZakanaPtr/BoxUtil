package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.*;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjObjObjPairMap;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.function.inttype.IntFunction;
import io.github.shiozakanaptr.acext.util.function.TeConsumer;
import io.github.shiozakanaptr.acext.util.function.TeFunction;
import io.github.shiozakanaptr.acext.util.function.TePredicate;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.BiFunction;
import java.util.function.Predicate;

/**
 * A {@link PairMap} implementation backed by a linear-probing open-addressing
 * hash table.
 *
 * <p>Compared with a {@code PairMap} implemented as a nested map (a map of
 * second keys to values keyed by the first key), this implementation has a
 * natural memory advantage: all mappings are stored in a flat table rather than
 * in many small per-first-key maps, avoiding the overhead of the nested
 * structure's containers.
 *
 * <p>The exception is when the number of distinct first keys and the number of
 * distinct second keys form a significantly skewed ratio. In that case, the
 * storage associated with one of the key dimensions is underutilized, so the
 * flat layout may waste memory compared with a nested-map design. For balanced
 * key distributions, the flat layout is generally the better choice.
 *
 * <p>To avoid unpredictable pauses, this implementation does not shrink
 * automatically when elements are removed by default. If reducing the capacity
 * is necessary, callers must invoke the {@link #shrink()} method explicitly or
 * set {@code autoShrink} to {@code true} at construction time.
 *
 * <p>The collections returned by view methods such as {@link #firstKeyCollection()},
 * {@link #secondKeyCollection()}, {@link #valueCollection()} and {@link #entrySet()}
 * are not cached in dedicated fields, so every call creates and returns a new object.
 * Callers that depend on these methods must cache the returned collection themselves
 * to avoid allocating a large number of short-lived objects across repeated calls.
 *
 * <p><b>Null handling:</b> This implementation does only not accept {@code null}
 * as the first and second key. Consult {@link MapExt} for the precise definition
 * of how null and primitive zero values are treated for keys and values.
 *
 * <p>This class is {@link Cloneable} and {@link Serializable}. The iteration
 * order of its views follows the internal probe sequence and is not guaranteed
 * to be stable across modifications.
 *
 * @param <L> the type of the first keys maintained by this map
 * @param <R> the type of the second keys maintained by this map
 * @param <V> the type of mapped values
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"unchecked", "UnusedReturnValue", "unused", "NullableProblems", "RedundantCast"})
public class ObjObjObjLinearProbingHashPairMap<L, R, V> implements ObjObjObjPairMap<L, R, V>, BinaryHashContainer<L, R>, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;

    protected final static Object NULL_KEY_A = null;
    protected final static Object NULL_KEY_B = null;

    protected transient int threshold = 0;
    protected transient int posMask;
    protected int size = 0;
    protected final float loadFactor;
    protected V defVal = null;
    protected final HashBehavior<L> hashBehaviorA;
    protected final HashBehavior<R> hashBehaviorB;
    protected transient Object[] keyTable;
    protected transient V[] valueTable;

    protected V[] newValueTable(int cap) {
        return (V[]) new Object[cap];
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param autoShrink when {@link #size()} falls below <b>1/4</b> of the current maximum capacity (as derived
     *                   from {@code loadFactor}) and {@link #capacity()} is greater than
     *                   {@link HashContainer#DEFAULT_INITIAL_CAPACITY},
     *                   {@link #shrink()} is called to release memory. However, it was never trigger if removes
     *                   by iterator. Defaults to {@code false}.
     */
    public ObjObjObjLinearProbingHashPairMap(int initialCapacity, float loadFactor, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior, boolean autoShrink) {
        final int capacity = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(initialCapacity, 2))) << 1;
        this.posMask = (capacity - 1) & 0x7ffffffe;
        final float rawLoadFactor = InternalCollectionUtil.checkHashLoadFactor(loadFactor, 0.2f, 0.95f);
        this.loadFactor = autoShrink ? -rawLoadFactor : rawLoadFactor;
        this.hashBehaviorA = Objects.requireNonNull(firstHashBehavior);
        this.hashBehaviorB = Objects.requireNonNull(secondHashBehavior);
        this.keyTable = new Object[capacity];
        this.valueTable = this.newValueTable(capacity >>> 1);
        this.calculateThreshold();
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjObjLinearProbingHashPairMap(int initialCapacity, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        this(initialCapacity, HashContainer.DEFAULT_LOAD_FACTOR, firstHashBehavior, secondHashBehavior, false);
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     */
    public ObjObjObjLinearProbingHashPairMap(int initialCapacity) {
        this(initialCapacity, HashBehaviorFactory.fibonacci(), HashBehaviorFactory.fibonacci());
    }

    public ObjObjObjLinearProbingHashPairMap() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjObjLinearProbingHashPairMap(final PairMap<? extends L, ? extends R, ? extends V> source, float loadFactor, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        this(Math.max(source.size(), 2), loadFactor, firstHashBehavior, secondHashBehavior, false);
        this.putAll(source);
    }

    /**
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjObjLinearProbingHashPairMap(final PairMap<? extends L, ? extends R, ? extends V> source, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, firstHashBehavior, secondHashBehavior);
    }

    public ObjObjObjLinearProbingHashPairMap(final PairMap<? extends L, ? extends R, ? extends V> source) {
        this(source, HashBehaviorFactory.fibonacci(), HashBehaviorFactory.fibonacci());
    }

    public void resize(int newCapacity) {
        if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
        final int minSize = InternalCollectionUtil.getHashTableCapacityHalf(this.size + 1, this.getLoadFactor()),
                newTargetCap = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))),
                newCap = Math.max(minSize, newTargetCap) << 1;
        if (newCap == this.getInternalCapacity()) return;

        final int newMask = (newCap - 1) & 0x7ffffffe, oldCap;
        final Object[] newKey = new Object[newCap], oldKey = this.keyTable;
        final V[] newValue = this.newValueTable(newCap >>> 1), oldValue = this.valueTable;

        if (this.size > 0) {
            final HashBehavior<L> behaviorA = this.hashBehaviorA;
            oldCap = oldKey.length;
            for (int i = -2; (i += 2) < oldCap;) {
                final Object currKeyA, currKeyB;
                if ((currKeyA = oldKey[i]) != ((L) NULL_KEY_A)) {
                    int pos = (behaviorA.mix(behaviorA.hashing(currKeyA), this.hashBehaviorB.hashing(currKeyB = oldKey[i + 1])) << 1) & newMask;
                    while (newKey[pos] != ((L) NULL_KEY_A)) {
                        pos = (pos + 2) & newMask;
                    }
                    newKey[pos] = currKeyA;
                    newKey[pos + 1] = currKeyB;
                    newValue[pos >>> 1] = oldValue[i >>> 1];
                }
            }
        }

        this.posMask = newMask;
        this.keyTable = newKey;
        this.valueTable = newValue;
        this.calculateThreshold();
    }

    public void reserve(int newMaxSize) {
        if (newMaxSize < 1) throw new IllegalArgumentException("Not a valid size: '" + newMaxSize + '\'');
        final int reqCap = InternalCollectionUtil.getHashTableCapacityHalf(newMaxSize + 1, this.getLoadFactor());
        if (reqCap > this.capacity()) this.resize(reqCap);
    }

    protected V removeAndShift(final Object[] tableL, int currPos) {
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final int valuePos;
        final V[] valueL = this.valueTable;
        final V result = valueL[currPos >>> 1];

        final int maskL = this.posMask;
        int lastHole = -1;
        Object currKeyA;
        for (int holePos = currPos, nextPos = holePos, dist = 2; (currKeyA = tableL[nextPos = (nextPos + 2) & maskL]) != ((L) NULL_KEY_A); dist += 2) {
            if (((nextPos - ((behaviorA.mix(behaviorA.hashing(currKeyA), this.hashBehaviorB.hashing(tableL[nextPos])) << 1) & maskL)) & maskL) >= dist) {
                final int nextValuePos;
                tableL[holePos] = currKeyA;
                tableL[holePos + 1] = tableL[nextPos + 1];
                valueL[holePos >>> 1] = valueL[nextPos >>> 1];
                holePos = lastHole = nextPos;
                dist = 0;
            }
        }
        if (lastHole == -1) lastHole = currPos;
        tableL[lastHole] = ((L) NULL_KEY_A);
        tableL[lastHole + 1] = ((R) NULL_KEY_B);
        valueL[lastHole >>> 1] = null;
        this.size--;
        return result;
    }

    protected void checkExpand() {
        if (++this.size >= this.threshold) this.resize(InternalCollectionUtil.expandHashArrayHalf(this.capacity()));
    }

    protected void checkAutoShrink() {
        if (this.isAutoShrink() && this.getInternalCapacity() > (HashContainer.DEFAULT_INITIAL_CAPACITY << 1)
                && this.size < this.threshold >>> 2) {
            this.shrink();
        }
    }

    protected int find(final Object[] keyL, final Object keyA, final Object keyB) {
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1;
        for (Object currKeyA; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                return pos;
            }
        }
        return ~pos;
    }

    protected V insert(final Object[] keyL, int pos, final L keyA, final R keyB, final V value) {
        final int realPos;
        keyL[realPos = ~pos] = keyA;
        keyL[realPos + 1] = keyB;
        this.valueTable[realPos >>> 1] = value;
        this.checkExpand();
        return value;
    }

    public V get(Object keyA, Object keyB) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        Object currKeyA;
        for (int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) return this.valueTable[pos >>> 1];
        }
        return this.defVal;
    }

    public V getOrDefault(Object keyA, Object keyB, V defaultValue) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        Object currKeyA;
        for (int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) return this.valueTable[pos >>> 1];
        }
        return defaultValue;
    }

    public V put(L keyA, R keyB, V value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1;
        for (Object currKeyA; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                final int valuePos;
                final V[] valueL;
                final V oldValue = (valueL = this.valueTable)[valuePos = pos >>> 1];
                valueL[valuePos] = value;
                return oldValue;
            }
        }
        keyL[pos] = keyA;
        keyL[pos + 1] = keyB;
        this.valueTable[pos >>> 1] = value;
        this.checkExpand();
        return this.defVal;
    }

    public V putIfAbsent(L keyA, R keyB, V value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final Object[] keyL;
        final int pos;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) {
            this.insert(keyL, pos, keyA, keyB, value);
            return this.defVal;
        }

        final int valuePos;
        final V[] valueL;
        final V result;
        if ((result = (valueL = this.valueTable)[valuePos = pos >>> 1]) != null) return result;
        valueL[valuePos] = value;
        return null;
    }

    public V remove(Object keyA, Object keyB) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        Object currKeyA;
        for (int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                final V result = this.removeAndShift(keyL, pos);
                this.checkAutoShrink();
                return result;
            }
        }
        return this.defVal;
    }

    public boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final Object[] keyL;
        final int pos;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) > -1 && Objects.equals(value, this.valueTable[pos >>> 1])) {
            this.removeAndShift(keyL, pos);
            this.checkAutoShrink();
            return true;
        }
        return false;
    }

    public V replace(L keyA, R keyB, V value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        Object currKeyA;
        for (int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                final int valuePos;
                final V[] valueL;
                final V result = (valueL = this.valueTable)[valuePos = pos >>> 1];
                valueL[valuePos] = value;
                return result;
            }
        }
        return this.defVal;
    }

    public boolean replace(L keyA, R keyB, V oldValue, V newValue) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos, valuePos;
        final V[] valueL = this.valueTable;
        if ((pos = this.find(this.keyTable, keyA, keyB)) > -1 && Objects.equals(oldValue, valueL[valuePos = pos >>> 1])) {
            valueL[valuePos] = newValue;
            return true;
        }
        return false;
    }

    public V computeIfAbsent(L keyA, R keyB, BiFunction<? super L, ? super R, ? extends V> mappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final V currValue;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) > -1 && (currValue = valueL[pos >>> 1]) != null) return currValue;

        final V newValue = mappingFunction.apply(keyA, keyB);
        if (newValue != null) {
            return pos < 0 ? this.insert(keyL, pos, keyA, keyB, newValue) : (valueL[pos >>> 1] = newValue);
        }
        return this.defVal;
    }

    public V computeIfPresent(L keyA, R keyB, TeFunction<? super L, ? super R, ? super V, ? extends V> remappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        final V[] valueL;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0 || (valueL = this.valueTable)[pos >>> 1] == null) return this.defVal;

        final int valuePos;
        final V newValue = remappingFunction.apply(keyA, keyB, valueL[valuePos = pos >>> 1]);
        if (newValue != null) {
            return valueL[valuePos] = newValue;
        }
        this.removeAndShift(keyL, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public V compute(L keyA, R keyB, TeFunction<? super L, ? super R, ? super V, ? extends V> remappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final V newValue = remappingFunction.apply(keyA, keyB, (pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0 ? null : valueL[pos >>> 1]);
        if (newValue != null) {
            return pos < 0 ? this.insert(keyL, pos, keyA, keyB, newValue) : (valueL[pos >>> 1] = newValue);
        }

        if (pos > -1) {
            this.removeAndShift(keyL, pos);
            this.checkAutoShrink();
        }
        return this.defVal;
    }

    public V merge(L keyA, R keyB, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) return this.insert(keyL, pos, keyA, keyB, value);

        final int valuePos;
        final V[] valueL = this.valueTable;
        final V oldValue = valueL[valuePos = pos >>> 1],
                newValue = oldValue != null ? remappingFunction.apply(oldValue, value) : value;
        if (newValue != null) {
            return valueL[valuePos] = newValue;
        }
        this.removeAndShift(keyL, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public V update(L keyA, R keyB, Function<? super V, ? extends V> updateFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final V newValue = updateFunction.apply((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0 ? this.defVal : valueL[pos >>> 1]);
        return pos < 0 ? this.insert(keyL, pos, keyA, keyB, newValue) : (valueL[pos >>> 1] = newValue);
    }

    public V remapping(L keyA, R keyB, TeFunction<? super L, ? super R, ? super V, ? extends Pair<? extends L, ? extends R>> remappingFunction, BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) return this.defVal;

        final V currValue;
        final Pair<? extends L, ? extends R> newKey = remappingFunction.apply(keyA, keyB, currValue = this.valueTable[pos >>> 1]);
        final boolean sameKey = newKey != null && this.hashBehaviorA.equals(newKey.left(), keyA) && this.hashBehaviorB.equals(newKey.right(), keyB);

        final boolean nullNewKey = newKey == null || newKey.left() == ((L) NULL_KEY_A) || newKey.right() == ((R) NULL_KEY_B);
        if (nullNewKey || !sameKey) {
            this.removeAndShift(keyL, pos);
            this.checkAutoShrink();
        }
        if (nullNewKey) return this.defVal;
        if (sameKey) return currValue;

        final Object[] newKeyL;
        final int newPos;
        if ((newPos = this.find(newKeyL = this.keyTable, newKey.left(), newKey.right())) < 0) return this.insert(newKeyL, newPos, newKey.left(), newKey.right(), currValue);

        final V[] newValueL;
        final int newValuePos;
        final V newValue = mergeFunction.apply((newValueL = this.valueTable)[newValuePos = newPos >>> 1], currValue);
        if (newValue != null) {
            return newValueL[newValuePos] = newValue;
        }
        this.removeAndShift(newKeyL, newPos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public void swap(PairMap<L, R, V> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof ObjObjObjLinearProbingHashPairMap<?, ?, ?>) {
            final ObjObjObjLinearProbingHashPairMap<L, R, V> src = (ObjObjObjLinearProbingHashPairMap<L, R, V>) source;
            if (Objects.equals(src.hashBehaviorA, this.hashBehaviorA) && Objects.equals(src.hashBehaviorB, this.hashBehaviorB) && this.getLoadFactor() == src.getLoadFactor()) {
                final int currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask,
                        currThreshold = this.threshold, srcThreshold = src.threshold;
                final Object[] currKey = this.keyTable, srcKey = src.keyTable;
                final V[] currValue = this.valueTable, srcValue = src.valueTable;

                src.size = currSize;
                src.posMask = currMask;
                src.threshold = currThreshold;
                src.keyTable = currKey;
                src.valueTable = currValue;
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
            final int capL;
            final Object[] oldKeyL, keyL = Arrays.copyOf(oldKeyL = this.keyTable, capL = oldKeyL.length);
            final V[] valueL = Arrays.copyOf(this.valueTable, capL >>> 1);

            this.clear();
            this.putAll(source);
            source.clear();
            for (int pos = -2; (pos += 2) < capL;) {
                final Object currKeyA;
                if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                    source.put((L) currKeyA, (R) keyL[pos + 1], valueL[pos >>> 1]);
                }
            }
        }
    }

    public boolean swapAt(L fromA, R fromB, L toA, R toB) {
        if (fromA == ((L) NULL_KEY_A) || fromB == ((R) NULL_KEY_B) || toA == ((L) NULL_KEY_A) || toB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final Object[] keyL;
        final int posA;
        if ((posA = this.find(keyL = this.keyTable, fromA, fromB)) < 0) return false;
        final int posB;
        if ((posB = this.find(keyL, toA, toB)) < 0) return false;

        final int valueAPos, valueBPos;
        final V[] valueL = this.valueTable;
        final V tmpValue = valueL[valueAPos = posA >>> 1];
        valueL[valueAPos] = valueL[valueBPos = posB >>> 1];
        valueL[valueBPos] = tmpValue;
        return true;
    }

    public boolean containsKey(Object keyA, Object keyB) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        Object currKeyA;
        for (int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                return true;
            }
        }
        return false;
    }

    public boolean containsFirstKey(Object keyA) {
        if (keyA == null) throw new NullPointerException();
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A) && Objects.equals(keyA, currKeyA)) return true;
        }
        return false;
    }

    public boolean containsSecondKey(Object keyB) {
        if (keyB == null) throw new NullPointerException();
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            if (keyL[pos] != ((L) NULL_KEY_A) && Objects.equals(keyB, keyL[pos + 1])) return true;
        }
        return false;
    }

    public boolean containsValue(Object value) {
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            if (keyL[pos] != ((L) NULL_KEY_A) && Objects.equals(value, valueL[pos >>> 1])) return true;
        }
        return false;
    }

    public void forEach(TeConsumer<? super L, ? super R, ? super V> action) {
        if (this.isEmpty()) return;

        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                action.accept((L) currKeyA, (R) keyL[pos + 1], valueL[pos >>> 1]);
            }
        }
    }

    public boolean forEachStill(@NotNull TePredicate<? super L, ? super R, ? super V> action) {
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                if (action.test((L) currKeyA, (R) keyL[pos + 1], valueL[pos >>> 1])) return true;
            }
        }
        return false;
    }

    public void replaceAll(TeFunction<? super L, ? super R, ? super V, ? extends V> function) {
        if (this.isEmpty()) return;

        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                final int valuePos;
                valueL[valuePos = pos >>> 1] = function.apply((L) currKeyA, (R) keyL[pos + 1], valueL[valuePos]);
            }
        }
    }

    public boolean removeIf(@NotNull TePredicate<? super L, ? super R, ? super V> filter) {
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        int remainingL = this.size;
        boolean result = false;
        for (int pos = -2; (pos += 2) < capL && remainingL > 0;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                remainingL--;
                if (filter.test((L) currKeyA, (R) keyL[pos + 1], valueL[pos >>> 1])) {
                    this.removeAndShift(keyL, pos);
                    result = true;
                }
            }
        }
        this.checkAutoShrink();
        return result;
    }

    public void putAll(PairMap<? extends L, ? extends R, ? extends V> m) {
        if (m == this || m.isEmpty()) return;
        if (m.size() >= this.remaining()) this.reserve(this.size + m.size() + 1);
        if (m instanceof ObjObjObjLinearProbingHashPairMap<?, ?, ?>) {
            final ObjObjObjLinearProbingHashPairMap<?, ?, ?> cast = (ObjObjObjLinearProbingHashPairMap<?, ?, ?>) m;
            final Object[] keyL;
            final V[] valueL = this.valueTable;
            final int capL = (keyL = this.keyTable).length;
            for (int pos = -2; (pos += 2) < capL;) {
                final Object currKeyA;
                if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                    this.put((L) currKeyA, (R) keyL[pos + 1], valueL[pos >>> 1]);
                }
            }
        } else m.forEach(this::put);
    }

    public boolean isAutoShrink() {
        return this.loadFactor < 0.0f;
    }

    public int getInternalCapacity() {
        return this.posMask + 2;
    }

    protected void calculateThreshold() {
        this.threshold = InternalCollectionUtil.getHashTableThresholdHalf(this.capacity(), this.getLoadFactor(), false);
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
        return this.getInternalCapacity() >>> 1;
    }

    public int remaining() {
        return this.threshold - this.size;
    }

    public float getLoadFactor() {
        return Math.abs(this.loadFactor);
    }

    public HashBehavior<L> getFirstBehavior() {
        return this.hashBehaviorA;
    }

    public HashBehavior<R> getSecondBehavior() {
        return this.hashBehaviorB;
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size < 1;
    }

    public ObjCollection<L> firstKeyCollection() {
        return new FirstKeyCollection();
    }

    public ObjCollection<R> secondKeyCollection() {
        return new SecondKeyCollection();
    }

    public ObjCollection<V> valueCollection() {
        return new ValueCollection();
    }

    public EntrySetExt<ObjObjObjPairMap.PairEntry<L, R, V>> entrySetRaw() {
        return new MapEntrySet();
    }

    public Object[] keyTable() {
        return this.keyTable;
    }

    public V[] valueTable() {
        return this.valueTable;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        Arrays.fill(this.keyTable, ((L) NULL_KEY_A));
        Arrays.fill(this.valueTable, null);
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final int newCap = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))) << 1;
        if (newCap == this.getInternalCapacity()) {
            this.clear();
        } else {
            this.posMask = (newCap - 1) & 0x7ffffffe;
            this.size = 0;
            this.keyTable = new Object[newCap];
            this.valueTable = this.newValueTable(newCap);
            this.calculateThreshold();
        }
    }

    public int hashCode() {
        if (this.isEmpty()) return 0;

        int result = 0;
        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                result += Objects.hashCode(currKeyA) ^ Objects.hashCode(keyL[pos + 1]) ^ Objects.hashCode(valueL[pos >>> 1]);
            }
        }
        return result;
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof PairMap<?, ?, ?>) {
            final PairMap<?, ?, ?> castMap = (PairMap<?, ?, ?>) o;
            if (castMap.size() != this.size()) return false;
            try {
                if (castMap instanceof ObjObjObjLinearProbingHashPairMap<?, ?, ?>) {
                    final ObjObjObjLinearProbingHashPairMap<?, ?, ?> cast = (ObjObjObjLinearProbingHashPairMap<?, ?, ?>) castMap;
                    final Object[] currKeyL = this.keyTable, srcKeyL = cast.keyTable;
                    final V[] currValueL = this.valueTable, srcValueL = (V[]) cast.valueTable;

                    final int capacity = srcKeyL.length;
                    for (int srcPos = -2; (srcPos += 2) < capacity;) {
                        final Object srcKeyA;
                        if ((srcKeyA = srcKeyL[srcPos]) != ((L) NULL_KEY_A)) {
                            final Object srcKeyB = srcKeyL[srcPos + 1];
                            final int currPos = this.find(currKeyL, srcKeyA, srcKeyB);
                            if (currPos < 0) return false;

                            if (!Objects.equals(srcValueL[srcPos >>> 1], currValueL[currPos >>> 1])) return false;
                        }
                    }
                    return true;
                } else {
                    final Object[] currKeyL = this.keyTable;
                    final V[] currValueL = this.valueTable;
                    for (PairMap.PairEntry<?, ?, ?> entry : castMap.entrySet()) {
                        final L srcKeyA = (L) entry.getFirstKey();
                        final R srcKeyB = (R) entry.getSecondKey();
                        final V srcValue = (V) entry.getValue();
                        final int currPos = this.find(currKeyL, srcKeyA, srcKeyB);
                        if (currPos < 0) return false;

                        if (!Objects.equals(srcValue, currValueL[currPos >>> 1])) return false;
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
        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                final Object currKeyB;
                final V currValue;
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append('[').append(currKeyA != this ? currKeyA : "(this Map)")
                        .append(',').append(' ')
                        .append((currKeyB = keyL[pos + 1]) != this ? currKeyB : "(this Map)")
                        .append(']')
                        .append('=')
                        .append((currValue = valueL[pos >>> 1]) != this ? currValue : "(this Map)");
            }
        }
        sb.append('}');
        return sb.toString();
    }

    public Object clone() {
        ObjObjObjLinearProbingHashPairMap<L, R, V> result;
        try {
            result = (ObjObjObjLinearProbingHashPairMap<L, R, V>) super.clone();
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

        final Object[] keyL;
        final V[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                out.writeObject(currKeyA);
                out.writeObject(keyL[pos + 1]);
                out.writeObject(valueL[pos >>> 1]);
            }
        }
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        final float checkLoadFactor = this.getLoadFactor();
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehaviorA);
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehaviorB);
        InternalCollectionUtil.SerialCheck.ioCheckHashLoadFactor(checkLoadFactor, 0.2f, 0.95f);
        InternalCollectionUtil.SerialCheck.ioCheckSize(this.size, 0, HashContainer.MAXIMUM_HALF_CAPACITY);
        final int capacity = InternalCollectionUtil.SerialCheck.ioGetHashTableCapacity(this.size, checkLoadFactor, HashContainer.MAXIMUM_HALF_CAPACITY) << 1;
        final int maskL = this.posMask = (capacity - 1) & 0x7ffffffe;
        final Object[] keyL = this.keyTable = new Object[capacity];
        final V[] valueL = this.valueTable = this.newValueTable(capacity >>> 1);

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        for (int i = this.size; i-- > 0;) {
            final L currKeyA = (L) in.readObject();
            final R currKeyB = (R) in.readObject();
            final V currValue = (V) in.readObject();

            int pos = (behaviorA.mix(behaviorA.hashing(currKeyA), this.hashBehaviorB.hashing(currKeyB)) << 1) & maskL;
            Object findKeyA;
            while ((findKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                if (behaviorA.equals(currKeyA, (L) findKeyA)) InternalCollectionUtil.SerialCheck.ioCheckElementIsDuplicate(currKeyA);
                pos = (pos + 2) & maskL;
            }
            keyL[pos] = currKeyA;
            keyL[pos + 1] = currKeyB;
            valueL[pos >>> 1] = currValue;
        }
        this.calculateThreshold();
    }

    protected <T> T[] prepareArray(T[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return InternalCollectionUtil.newEmptyArray(a, sizeL);
        if (a.length > sizeL) a[sizeL] = null;
        return a;
    }

    protected <T> T[] slotToArray(T[] a, IntFunction<Object> function) {
        if (this.isEmpty()) return a;

        int idx = 0;
        final Object[] keyL;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            if (keyL[pos] != ((L) NULL_KEY_A)) a[idx++] = (T) function.apply(pos);
        }
        return a;
    }

    protected class Node implements ObjObjObjPairMap.PairEntry<L, R, V> {
        protected int pos;

        protected Node update(int pos) {
            this.pos = pos;
            return this;
        }

        protected Node() {}

        protected Node(int pos) {
            this.pos = pos;
        }

        public L getFirstKey() {
            return (L) ObjObjObjLinearProbingHashPairMap.this.keyTable[this.pos];
        }

        public R getSecondKey() {
            return (R) ObjObjObjLinearProbingHashPairMap.this.keyTable[this.pos + 1];
        }

        public V getValue() {
            return ObjObjObjLinearProbingHashPairMap.this.valueTable[this.pos >>> 1];
        }

        public V setValue(V newValue) {
            final int posL = this.pos >>> 1;
            final V[] valueL = ObjObjObjLinearProbingHashPairMap.this.valueTable;
            final V oldValue = valueL[posL];
            valueL[posL] = newValue;
            return oldValue;
        }

        public String toString() {
            final int posL = this.pos;
            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            return "[" + keyL[posL] + ", " + keyL[posL + 1] + "]=" + ObjObjObjLinearProbingHashPairMap.this.valueTable[posL >>> 1];
        }

        public int hashCode() {
            final int posL = this.pos;
            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            return Objects.hashCode(keyL[posL]) ^ Objects.hashCode(keyL[posL + 1]) ^ Objects.hashCode(ObjObjObjLinearProbingHashPairMap.this.valueTable[posL >>> 1]);
        }

        public boolean equals(Object obj) {
            if (obj == this) return true;

            if (!(obj instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> cast = (PairMap.PairEntry<?, ?, ?>) obj;
            final int posL = this.pos;
            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            return Objects.equals(keyL[posL], cast.getFirstKey())
                    && Objects.equals(keyL[posL + 1], cast.getFirstKey())
                    && Objects.equals(ObjObjObjLinearProbingHashPairMap.this.valueTable[posL >>> 1], cast.getValue());
        }
    }

    protected abstract class MapIterator<C> {
        protected int remaining = ObjObjObjLinearProbingHashPairMap.this.size;
        protected int posPre = -1;
        protected int pos = -1;

        public boolean hasNext() {
            return this.remaining > 0;
        }

        public int nextPos() {
            if (this.remaining < 1) throw new NoSuchElementException();

            final Object[] keyL;
            final int capL = (keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable).length;
            for (int i = this.pos + 2; true; i += 2) {
                if (i >= capL) throw new ConcurrentModificationException();
                if (keyL[i] != ((L) NULL_KEY_A)) {
                    this.remaining--;
                    return this.posPre = this.pos = i;
                }
            }
        }

        public void remove() {
            final int posPreL;
            if ((posPreL = this.posPre) < 0) throw new IllegalStateException();
            ObjObjObjLinearProbingHashPairMap.this.removeAndShift(ObjObjObjLinearProbingHashPairMap.this.keyTable, posPreL);
            this.pos--;
            this.posPre = -1;
        }

        protected abstract void consumerProxy(C action, L keyA, int pos);

        public void forEachRemaining(C action) {
            int remainingL;
            if ((remainingL = this.remaining) < 1) return;
            final Object[] keyAL;
            final int capL = (keyAL = ObjObjObjLinearProbingHashPairMap.this.keyTable).length;
            int findPre = this.posPre;
            for (int i = this.pos + 2; i < capL; i += 2) {
                final Object currKeyA;
                if ((currKeyA = keyAL[i]) != ((L) NULL_KEY_A)) {
                    remainingL--;
                    this.consumerProxy(action, (L) currKeyA, findPre = i);
                }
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
            this.estSize = ObjObjObjLinearProbingHashPairMap.this.size;
            return this.limitCap = ObjObjObjLinearProbingHashPairMap.this.keyTable.length;
        }

        protected abstract S splitProxy(int index, int limitCap, int estSize);

        public S trySplit() {
            final int newLimit = this.getLimitCap() >>> 1, newIndex = this.index, midIndex = (newIndex + newLimit) >>> 1;
            return newIndex < midIndex ? this.splitProxy(newIndex, (this.index = midIndex) << 1, this.estSize >>>= 1) : null;
        }

        protected abstract void consumerProxy(C action, L keyA, int pos);

        public boolean tryAdvance(C action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index << 1;
            for (final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable; idxL < currLimit; idxL++) {
                final Object currKeyA;
                if ((currKeyA = keyL[idxL]) != ((L) NULL_KEY_A)) {
                    this.consumerProxy(action, (L) currKeyA, idxL);
                    this.index = (idxL + 2) >>> 1;
                    return true;
                }
            }
            this.index = idxL >>> 1;
            return false;
        }

        public void forEachRemaining(C action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index << 1;
            for (final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable; idxL < currLimit; idxL++) {
                final Object currKeyA;
                if ((currKeyA = keyL[idxL]) != ((L) NULL_KEY_A)) this.consumerProxy(action, (L) currKeyA, idxL);
            }
            this.index = idxL >>> 1;
        }

        public long estimateSize() {
            this.getLimitCap();
            return this.estSize;
        }

        public int characteristics() {
            return this.limitCap < 0 || this.estSize == ObjObjObjLinearProbingHashPairMap.this.size ? Spliterator.SIZED : 0;
        }
    }

    protected class FirstKeyIterator extends MapIterator<Consumer<? super L>> implements Iterator<L> {
        public L next() {
            return (L) ObjObjObjLinearProbingHashPairMap.this.keyTable[this.nextPos()];
        }

        protected void consumerProxy(Consumer<? super L> action, L keyA, int pos) {
            action.accept(keyA);
        }
    }

    protected class SecondKeyIterator extends MapIterator<Consumer<? super R>> implements Iterator<R> {
        public R next() {
            return (R) ObjObjObjLinearProbingHashPairMap.this.keyTable[this.nextPos() + 1];
        }

        protected void consumerProxy(Consumer<? super R> action, L keyA, int pos) {
            action.accept((R) ObjObjObjLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }
    }

    protected class ValueIterator extends MapIterator<Consumer<? super V>> implements Iterator<V> {
        public V next() {
            return ObjObjObjLinearProbingHashPairMap.this.valueTable[this.nextPos() >>> 1];
        }

        protected void consumerProxy(Consumer<? super V> action, L keyA, int pos) {
            action.accept(ObjObjObjLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }
    }

    protected class MapEntryIterator extends MapIterator<Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>>> implements Iterator<ObjObjObjPairMap.PairEntry<L, R, V>> {
        public ObjObjObjPairMap.PairEntry<L, R, V> next() {
            return new Node(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>> action, L keyA, int pos) {
            action.accept(new Node(pos));
        }
    }

    protected class MapEntryViewIterator extends MapIterator<Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>>> implements Iterator<ObjObjObjPairMap.PairEntry<L, R, V>> {
        protected final Node tmpEntry = new Node();

        public ObjObjObjPairMap.PairEntry<L, R, V> next() {
            return this.tmpEntry.update(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>> action, L keyA, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }
    }

    protected class FirstKeySpliterator extends MapSpliterator<Consumer<? super L>, Spliterator<L>> implements Spliterator<L> {
        protected FirstKeySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<L> splitProxy(int index, int limitCap, int estSize) {
            return new FirstKeySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super L> action, L keyA, int pos) {
            action.accept(keyA);
        }
    }

    protected class SecondKeySpliterator extends MapSpliterator<Consumer<? super R>, Spliterator<R>> implements Spliterator<R> {
        protected SecondKeySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<R> splitProxy(int index, int limitCap, int estSize) {
            return new SecondKeySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super R> action, L keyA, int pos) {
            action.accept((R) ObjObjObjLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }
    }

    protected class ValueSpliterator extends MapSpliterator<Consumer<? super V>, Spliterator<V>> implements Spliterator<V> {
        protected ValueSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<V> splitProxy(int index, int limitCap, int estSize) {
            return new ValueSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super V> action, L keyA, int pos) {
            action.accept(ObjObjObjLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }
    }

    protected class MapEntrySpliterator extends MapSpliterator<Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>>, Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>>> implements Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>> {
        protected MapEntrySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntrySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>> action, L keyA, int pos) {
            action.accept(new Node(pos));
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjObjLinearProbingHashPairMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class MapEntryViewSpliterator extends MapSpliterator<Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>>, Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>>> implements Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>> {
        protected final Node tmpEntry = new Node();

        protected MapEntryViewSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntryViewSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>> action, L keyA, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjObjLinearProbingHashPairMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class FirstKeyCollection extends AbstractObjCollection<L> {
        public void resize(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjObjLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return ObjObjObjLinearProbingHashPairMap.this.containsFirstKey(o);
        }

        public boolean removeElement(Object o) {
            if (ObjObjObjLinearProbingHashPairMap.this.isEmpty()) return false;

            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                Object currKeyA;
                if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A) && Objects.equals(o, currKeyA)) {
                    ObjObjObjLinearProbingHashPairMap.this.removeAndShift(keyL, pos);
                    ObjObjObjLinearProbingHashPairMap.this.checkAutoShrink();
                }
            }
            return false;
        }

        public void forEach(Consumer<? super L> action) {
            if (ObjObjObjLinearProbingHashPairMap.this.isEmpty()) return;

            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                final Object currKeyA;
                if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                    action.accept((L) currKeyA);
                }
            }
        }

        public boolean removeIf(@NotNull Predicate<? super L> filter) {
            return ObjObjObjLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> filter.test(l_t));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjObjLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> !c.contains(l_t));
        }

        public int capacity() {
            return ObjObjObjLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjObjLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjObjLinearProbingHashPairMap.this.size;
        }

        public Iterator<L> iterator() {
            return new FirstKeyIterator();
        }

        public Spliterator<L> spliterator() {
            return new FirstKeySpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjObjLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjObjLinearProbingHashPairMap.this.size], pos -> ObjObjObjLinearProbingHashPairMap.this.keyTable[pos]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(ObjObjObjLinearProbingHashPairMap.this.prepareArray(a), pos -> ObjObjObjLinearProbingHashPairMap.this.keyTable[pos]);
        }
    }

    protected class SecondKeyCollection extends AbstractObjCollection<R> {
        public void resize(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjObjLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return ObjObjObjLinearProbingHashPairMap.this.containsSecondKey(o);
        }

        public boolean removeElement(Object o) {
            if (ObjObjObjLinearProbingHashPairMap.this.isEmpty()) return false;

            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A) && Objects.equals(o, keyL[pos + 1])) {
                    ObjObjObjLinearProbingHashPairMap.this.removeAndShift(keyL, pos);
                    ObjObjObjLinearProbingHashPairMap.this.checkAutoShrink();
                }
            }
            return false;
        }

        public void forEach(Consumer<? super R> action) {
            if (ObjObjObjLinearProbingHashPairMap.this.isEmpty()) return;

            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A)) {
                    action.accept((R) keyL[pos + 1]);
                }
            }
        }

        public boolean removeIf(@NotNull Predicate<? super R> filter) {
            return ObjObjObjLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> filter.test(l_u));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjObjLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> !c.contains(l_u));
        }

        public int capacity() {
            return ObjObjObjLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjObjLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjObjLinearProbingHashPairMap.this.size;
        }

        public Iterator<R> iterator() {
            return new SecondKeyIterator();
        }

        public Spliterator<R> spliterator() {
            return new SecondKeySpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjObjLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjObjLinearProbingHashPairMap.this.size], pos -> ObjObjObjLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(ObjObjObjLinearProbingHashPairMap.this.prepareArray(a), pos -> ObjObjObjLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }
    }

    protected class ValueCollection extends AbstractObjCollection<V> {
        public void resize(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjObjLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(long o) {
            return ObjObjObjLinearProbingHashPairMap.this.containsValue(o);
        }

        public boolean removeElement(Object o) {
            if (ObjObjObjLinearProbingHashPairMap.this.isEmpty()) return false;

            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            final V[] valueL = ObjObjObjLinearProbingHashPairMap.this.valueTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A) && Objects.equals(o, valueL[pos >>> 1])) {
                    ObjObjObjLinearProbingHashPairMap.this.removeAndShift(keyL, pos);
                    ObjObjObjLinearProbingHashPairMap.this.checkAutoShrink();
                }
            }
            return false;
        }

        public void forEach(Consumer<? super V> action) {
            if (ObjObjObjLinearProbingHashPairMap.this.isEmpty()) return;

            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            final V[] valueL = ObjObjObjLinearProbingHashPairMap.this.valueTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A)) {
                    action.accept(valueL[pos >>> 1]);
                }
            }
        }

        public boolean removeIf(@NotNull Predicate<? super V> filter) {
            return ObjObjObjLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> filter.test(l_v));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjObjLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> !c.contains(l_v));
        }

        public int capacity() {
            return ObjObjObjLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjObjLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjObjLinearProbingHashPairMap.this.size;
        }

        public Iterator<V> iterator() {
            return new ValueIterator();
        }

        public Spliterator<V> spliterator() {
            return new ValueSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjObjLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjObjLinearProbingHashPairMap.this.size], pos -> ObjObjObjLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(ObjObjObjLinearProbingHashPairMap.this.prepareArray(a), pos -> ObjObjObjLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }
    }

    protected class MapEntrySet extends AbstractObjSet<ObjObjObjPairMap.PairEntry<L, R, V>> implements EntrySetExt<ObjObjObjPairMap.PairEntry<L, R, V>> {
        protected final Node tmpEntry = new Node();

        public void resize(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjObjLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            if (!(o instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> entryCast = (PairMap.PairEntry<?, ?, ?>) o;
            final Object keyA = entryCast.getFirstKey(), keyB = entryCast.getSecondKey(), value = entryCast.getValue();
            final int pos = ObjObjObjLinearProbingHashPairMap.this.find(ObjObjObjLinearProbingHashPairMap.this.keyTable, keyA, keyB);
            return pos > -1 && Objects.equals(value, ObjObjObjLinearProbingHashPairMap.this.valueTable[pos]);
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> entryCast = (PairMap.PairEntry<?, ?, ?>) o;
            return ObjObjObjLinearProbingHashPairMap.this.remove(entryCast.getFirstKey(), entryCast.getSecondKey(), entryCast.getValue());
        }

        protected void forEachProxy(Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>> action, IntFunction<ObjObjObjPairMap.PairEntry<L, R, V>> supplier) {
            final Object[] keyL = ObjObjObjLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A)) {
                    action.accept(supplier.apply(pos));
                }
            }
        }

        public void forEach(Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>> action) {
            this.forEachProxy(action, Node::new);
        }

        public void viewForEach(Consumer<? super ObjObjObjPairMap.PairEntry<L, R, V>> action) {
            this.forEachProxy(action, this.tmpEntry::update);
        }

        public int capacity() {
            return ObjObjObjLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjObjLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjObjLinearProbingHashPairMap.this.size;
        }

        public Iterator<ObjObjObjPairMap.PairEntry<L, R, V>> iterator() {
            return new MapEntryIterator();
        }

        public Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>> spliterator() {
            return new MapEntrySpliterator(0, -1, 0);
        }

        public Iterator<ObjObjObjPairMap.PairEntry<L, R, V>> viewIterator() {
            return new MapEntryViewIterator();
        }

        public Spliterator<ObjObjObjPairMap.PairEntry<L, R, V>> viewSpliterator() {
            return new MapEntryViewSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjObjLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjObjLinearProbingHashPairMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjObjLinearProbingHashPairMap.this.size], Node::new);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjObjLinearProbingHashPairMap.this.slotToArray(ObjObjObjLinearProbingHashPairMap.this.prepareArray(a), Node::new);
        }
    }
}
