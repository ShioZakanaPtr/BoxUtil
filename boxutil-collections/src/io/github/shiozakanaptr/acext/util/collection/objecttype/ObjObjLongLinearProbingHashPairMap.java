package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.*;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongIterator;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSpliterator;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjObjLongPairMap;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.collection.longtype.AbstractLongCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.IntFunction;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.objecttype.*;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.BiFunction;
import java.util.function.LongConsumer;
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
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"unchecked", "UnusedReturnValue", "unused", "NullableProblems", "deprecation", "RedundantCast"})
public class ObjObjLongLinearProbingHashPairMap<L, R> implements ObjObjLongPairMap<L, R>, BinaryHashContainer<L, R>, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;

    protected final static Object NULL_KEY_A = null;
    protected final static Object NULL_KEY_B = null;

    protected transient int threshold = 0;
    protected transient int posMask;
    protected int size = 0;
    protected final float loadFactor;
    protected long defVal = 0;
    protected final HashBehavior<L> hashBehaviorA;
    protected final HashBehavior<R> hashBehaviorB;
    protected transient Object[] keyTable;
    protected transient long[] valueTable;

    protected long[] newValueTable(int cap) {
        return new long[cap];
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
    public ObjObjLongLinearProbingHashPairMap(int initialCapacity, float loadFactor, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior, boolean autoShrink) {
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
    public ObjObjLongLinearProbingHashPairMap(int initialCapacity, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        this(initialCapacity, HashContainer.DEFAULT_LOAD_FACTOR, firstHashBehavior, secondHashBehavior, false);
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     */
    public ObjObjLongLinearProbingHashPairMap(int initialCapacity) {
        this(initialCapacity, HashBehaviorFactory.fibonacci(), HashBehaviorFactory.fibonacci());
    }

    public ObjObjLongLinearProbingHashPairMap() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjLongLinearProbingHashPairMap(final PairMap<? extends L, ? extends R, ? extends Long> source, float loadFactor, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        this(Math.max(source.size(), 2), loadFactor, firstHashBehavior, secondHashBehavior, false);
        this.putAll(source);
    }

    /**
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjLongLinearProbingHashPairMap(final PairMap<? extends L, ? extends R, ? extends Long> source, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, firstHashBehavior, secondHashBehavior);
    }

    public ObjObjLongLinearProbingHashPairMap(final PairMap<? extends L, ? extends R, ? extends Long> source) {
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
        final long[] newValue = this.newValueTable(newCap >>> 1), oldValue = this.valueTable;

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

    protected long removeAndShift(final Object[] tableL, int currPos) {
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final int valuePos;
        final long[] valueL = this.valueTable;
        final long result = valueL[currPos >>> 1];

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

    protected long insert(final Object[] keyL, int pos, final L keyA, final R keyB, final long value) {
        final int realPos;
        keyL[realPos = ~pos] = keyA;
        keyL[realPos + 1] = keyB;
        this.valueTable[realPos >>> 1] = value;
        this.checkExpand();
        return value;
    }

    public long getRaw(Object keyA, Object keyB) {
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

    public long getOrDefault(Object keyA, Object keyB, long defaultValue) {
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

    public long put(L keyA, R keyB, long value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1;
        for (Object currKeyA; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                final int valuePos;
                final long[] valueL;
                final long oldValue = (valueL = this.valueTable)[valuePos = pos >>> 1];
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

    public long putIfAbsent(L keyA, R keyB, long value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final Object[] keyL;
        final int pos;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) {
            this.insert(keyL, pos, keyA, keyB, value);
            return this.defVal;
        }
        return this.valueTable[pos >>> 1];
    }

    public long getAndAdd(L keyA, R keyB, long delta) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final Object[] keyL;
        final int pos;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) {
            final long defValue;
            this.insert(keyL, pos, keyA, keyB, (long) ((defValue = this.defVal) + delta));
            return defValue;
        }
        final int valuePos;
        final long[] valueL;
        final long oldValue = (valueL = this.valueTable)[valuePos = pos >>> 1];
        valueL[valuePos] += delta;
        return oldValue;
    }

    public long removeRaw(Object keyA, Object keyB) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        Object currKeyA;
        for (int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                final long result = this.removeAndShift(keyL, pos);
                this.checkAutoShrink();
                return result;
            }
        }
        return this.defVal;
    }

    public boolean remove(Object keyA, Object keyB, long value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final Object[] keyL;
        final int pos;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) > -1 && value == this.valueTable[pos >>> 1]) {
            this.removeAndShift(keyL, pos);
            this.checkAutoShrink();
            return true;
        }
        return false;
    }

    public long replace(L keyA, R keyB, long value) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask;
        final Object[] keyL = this.keyTable;
        Object currKeyA;
        for (int pos = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)) << 1; (currKeyA = keyL[pos &= maskL]) != ((L) NULL_KEY_A); pos += 2) {
            if (behaviorA.equals(keyA, (L) currKeyA) && behaviorB.equals(keyB, (R) keyL[pos + 1])) {
                final int valuePos;
                final long[] valueL;
                final long result = (valueL = this.valueTable)[valuePos = pos >>> 1];
                valueL[valuePos] = value;
                return result;
            }
        }
        return this.defVal;
    }

    public boolean replace(L keyA, R keyB, long oldValue, long newValue) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos, valuePos;
        final long[] valueL = this.valueTable;
        if ((pos = this.find(this.keyTable, keyA, keyB)) > -1 && oldValue == valueL[valuePos = pos >>> 1]) {
            valueL[valuePos] = newValue;
            return true;
        }
        return false;
    }

    public long computeIfAbsentRaw(L keyA, R keyB, BiFunction<? super L, ? super R, ? extends Long> mappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) > -1) return this.valueTable[pos];

        final Long newValue = mappingFunction.apply(keyA, keyB);
        if (newValue != null) {
            return this.insert(keyL, pos, keyA, keyB, newValue);
        }
        return this.defVal;
    }

    public long computeIfPresent(L keyA, R keyB, ObjObjLongTeFunction<? super L, ? super R, ? extends Long> remappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) return this.defVal;

        final int valuePos;
        final long[] valueL;
        final Long newValue = remappingFunction.apply(keyA, keyB, (valueL = this.valueTable)[valuePos = pos >>> 1]);
        if (newValue != null) {
            return valueL[valuePos] = newValue;
        }
        this.removeAndShift(keyL, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public long compute(L keyA, R keyB, ObjObjLongTeFunction<? super L, ? super R, ? extends Long> remappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        final long[] valueL = this.valueTable;
        final Long newValue = remappingFunction.apply(keyA, keyB, (pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0 ? this.defVal : valueL[pos]);
        if (newValue != null) {
            return pos < 0 ? this.insert(keyL, pos, keyA, keyB, newValue) : (valueL[pos >>> 1] = newValue);
        }

        if (pos > -1) {
            this.removeAndShift(keyL, pos);
            this.checkAutoShrink();
        }
        return this.defVal;
    }

    public long merge(L keyA, R keyB, long value, LongLongBiFunction<? extends Long> remappingFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) return this.insert(keyL, pos, keyA, keyB, value);

        final int valuePos;
        final long[] valueL;
        final Long newValue = remappingFunction.apply((valueL = this.valueTable)[valuePos = pos >>> 1], value);
        if (newValue != null) {
            return valueL[valuePos] = newValue;
        }
        this.removeAndShift(keyL, pos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public long update(L keyA, R keyB, LongUnaryOperator updateFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        final long[] valueL = this.valueTable;
        final long newValue = updateFunction.apply((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0 ? this.defVal : valueL[pos >>> 1]);
        return pos < 0 ? this.insert(keyL, pos, keyA, keyB, newValue) : (valueL[pos >>> 1] = newValue);
    }

    public long remapping(L keyA, R keyB, ObjObjLongTeFunction<? super L, ? super R, ? extends Pair<? extends L, ? extends R>> remappingFunction, LongLongBiFunction<? extends Long> mergeFunction) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();

        final int pos;
        final Object[] keyL;
        if ((pos = this.find(keyL = this.keyTable, keyA, keyB)) < 0) return this.defVal;

        final long currValue;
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

        final long[] newValueL;
        final int newValuePos;
        final Long newValue = mergeFunction.apply((newValueL = this.valueTable)[newValuePos = newPos >>> 1], currValue);
        if (newValue != null) {
            return newValueL[newValuePos] = newValue;
        }
        this.removeAndShift(newKeyL, newPos);
        this.checkAutoShrink();
        return this.defVal;
    }

    public void swap(PairMap<L, R, Long> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof ObjObjLongLinearProbingHashPairMap<?, ?>) {
            final ObjObjLongLinearProbingHashPairMap<L, R> src = (ObjObjLongLinearProbingHashPairMap<L, R>) source;
            if (Objects.equals(src.hashBehaviorA, this.hashBehaviorA) && Objects.equals(src.hashBehaviorB, this.hashBehaviorB) && this.getLoadFactor() == src.getLoadFactor()) {
                final int currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask,
                        currThreshold = this.threshold, srcThreshold = src.threshold;
                final Object[] currKey = this.keyTable, srcKey = src.keyTable;
                final long[] currValue = this.valueTable, srcValue = src.valueTable;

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
            final long[] valueL = Arrays.copyOf(this.valueTable, capL >>> 1);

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
        final long[] valueL = this.valueTable;
        final long tmpValue = valueL[valueAPos = posA >>> 1];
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
        if (keyA == ((L) NULL_KEY_A)) throw new NullPointerException();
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
        if (keyB == ((R) NULL_KEY_B)) throw new NullPointerException();
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            if (keyL[pos] != ((L) NULL_KEY_A) && Objects.equals(keyB, keyL[pos + 1])) return true;
        }
        return false;
    }

    public boolean containsValue(long value) {
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final long[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            if (keyL[pos] != ((L) NULL_KEY_A) && value == valueL[pos >>> 1]) return true;
        }
        return false;
    }

    public void forEach(ObjObjLongTeConsumer<? super L, ? super R> action) {
        if (this.isEmpty()) return;

        final Object[] keyL;
        final long[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                action.accept((L) currKeyA, (R) keyL[pos + 1], valueL[pos >>> 1]);
            }
        }
    }

    public void replaceAll(ObjObjLongTeOperator<? super L, ? super R> function) {
        if (this.isEmpty()) return;

        final Object[] keyL;
        final long[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                final int valuePos;
                valueL[valuePos = pos >>> 1] = function.apply((L) currKeyA, (R) keyL[pos + 1], valueL[valuePos]);
            }
        }
    }

    public boolean removeIf(@NotNull ObjObjLongTePredicate<? super L, ? super R> filter) {
        if (this.isEmpty()) return false;

        final Object[] keyL;
        final long[] valueL = this.valueTable;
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

    public void putAll(PairMap<? extends L, ? extends R, ? extends Long> m) {
        if (m == this || m.isEmpty()) return;
        if (m.size() >= this.remaining()) this.reserve(this.size + m.size() + 1);
        if (m instanceof ObjObjLongLinearProbingHashPairMap<?, ?>) {
            final ObjObjLongLinearProbingHashPairMap<?, ?> cast = (ObjObjLongLinearProbingHashPairMap<?, ?>) m;
            final Object[] keyL;
            final long[] valueL = this.valueTable;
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
        this.threshold = InternalCollectionUtil.getHashTableThresholdHalf(this.capacity(), this.loadFactor, false);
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

    public LongCollection valueCollection() {
        return new ValueCollection();
    }

    public EntrySetExt<ObjObjLongPairMap.PairEntry<L, R>> entrySetRaw() {
        return new MapEntrySet();
    }

    public Object[] keyTable() {
        return this.keyTable;
    }

    public long[] valueTable() {
        return this.valueTable;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        Arrays.fill(this.keyTable, ((L) NULL_KEY_A));
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final int newCap = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))) << 1;
        if (newCap == this.getInternalCapacity()) {
            this.clear();
        } else {
            this.posMask = newCap - 1;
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
        final long[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                result += Objects.hashCode(currKeyA) ^ Objects.hashCode(keyL[pos + 1]) ^ Long.hashCode(valueL[pos >>> 1]);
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
                if (castMap instanceof ObjObjLongLinearProbingHashPairMap<?, ?>) {
                    final ObjObjLongLinearProbingHashPairMap<?, ?> cast = (ObjObjLongLinearProbingHashPairMap<?, ?>) castMap;
                    final Object[] currKeyL = this.keyTable, srcKeyL = cast.keyTable;
                    final long[] currValueL = this.valueTable, srcValueL = cast.valueTable;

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
                    final long[] currValueL = this.valueTable;
                    for (PairMap.PairEntry<?, ?, ?> entry : castMap.entrySet()) {
                        final L srcKeyA = (L) entry.getFirstKey();
                        final R srcKeyB = (R) entry.getSecondKey();
                        final Long srcValue = (Long) entry.getValue();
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
        final long[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                final Object currKeyB;
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append('[').append(currKeyA != this ? currKeyA : "(this Map)")
                        .append(',').append(' ')
                        .append((currKeyB = keyL[pos + 1]) != this ? currKeyB : "(this Map)")
                        .append(']')
                        .append('=')
                        .append(valueL[pos >>> 1]);
            }
        }
        sb.append('}');
        return sb.toString();
    }

    public Object clone() {
        ObjObjLongLinearProbingHashPairMap<L, R> result;
        try {
            result = (ObjObjLongLinearProbingHashPairMap<L, R>) super.clone();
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
        final long[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            final Object currKeyA;
            if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                out.writeObject(currKeyA);
                out.writeObject(keyL[pos + 1]);
                out.writeLong(valueL[pos >>> 1]);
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
        final int capacity = InternalCollectionUtil.SerialCheck.ioGetHashTableCapacity(this.size, checkLoadFactor, HashContainer.MAXIMUM_HALF_CAPACITY);
        final int maskL = this.posMask = (capacity - 1) & 0x7ffffffe;
        final Object[] keyL = this.keyTable = new Object[capacity];
        final long[] valueL = this.valueTable = this.newValueTable(capacity >>> 1);

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        for (int i = this.size; i-- > 0;) {
            final L currKeyA = (L) in.readObject();
            final R currKeyB = (R) in.readObject();
            final long currValue = in.readLong();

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

    protected long[] prepareArray(long[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return this.newValueTable(sizeL);
        if (a.length > sizeL) a[sizeL] = 0;
        return a;
    }

    protected long[] valueToArray(long[] a) {
        if (this.isEmpty()) return a;

        int idx = 0;
        final Object[] keyL;
        final long[] valueL = this.valueTable;
        final int capL = (keyL = this.keyTable).length;
        for (int pos = -2; (pos += 2) < capL;) {
            if (keyL[pos] != ((L) NULL_KEY_A)) a[idx++] = valueL[pos];
        }
        return a;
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

    protected class Node implements ObjObjLongPairMap.PairEntry<L, R> {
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
            return (L) ObjObjLongLinearProbingHashPairMap.this.keyTable[this.pos];
        }

        public R getSecondKey() {
            return (R) ObjObjLongLinearProbingHashPairMap.this.keyTable[this.pos + 1];
        }

        public long getValueRaw() {
            return ObjObjLongLinearProbingHashPairMap.this.valueTable[this.pos >>> 1];
        }

        public long setValue(long newValue) {
            final int posL = this.pos >>> 1;
            final long[] valueL = ObjObjLongLinearProbingHashPairMap.this.valueTable;
            final long oldValue = valueL[posL];
            valueL[posL] = newValue;
            return oldValue;
        }

        public String toString() {
            final int posL = this.pos;
            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            return "[" + keyL[posL] + ", " + keyL[posL + 1] + "]=" + ObjObjLongLinearProbingHashPairMap.this.valueTable[posL >>> 1];
        }

        public int hashCode() {
            final int posL = this.pos;
            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            return Objects.hashCode(keyL[posL]) ^ Objects.hashCode(keyL[posL + 1]) ^ Long.hashCode(ObjObjLongLinearProbingHashPairMap.this.valueTable[posL >>> 1]);
        }

        public boolean equals(Object obj) {
            if (obj == this) return true;

            if (!(obj instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> cast = (PairMap.PairEntry<?, ?, ?>) obj;
            final int posL = this.pos;
            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            return Objects.equals(keyL[posL], cast.getFirstKey())
                    && Objects.equals(keyL[posL + 1], cast.getFirstKey())
                    && Objects.equals(ObjObjLongLinearProbingHashPairMap.this.valueTable[posL >>> 1], cast.getValue());
        }
    }

    protected abstract class MapIterator<C> {
        protected int remaining = ObjObjLongLinearProbingHashPairMap.this.size;
        protected int posPre = -1;
        protected int pos = -1;

        public boolean hasNext() {
            return this.remaining > 0;
        }

        public int nextPos() {
            if (this.remaining < 1) throw new NoSuchElementException();

            final Object[] keyL;
            final int capL = (keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable).length;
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
            ObjObjLongLinearProbingHashPairMap.this.removeAndShift(ObjObjLongLinearProbingHashPairMap.this.keyTable, posPreL);
            this.pos--;
            this.posPre = -1;
        }

        protected abstract void consumerProxy(C action, L keyA, int pos);

        public void forEachRemaining(C action) {
            int remainingL;
            if ((remainingL = this.remaining) < 1) return;
            final Object[] keyL;
            final int capL = (keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable).length;
            int findPre = this.posPre;
            for (int i = this.pos + 2; i < capL; i += 2) {
                final Object currKeyA;
                if ((currKeyA = keyL[i]) != ((L) NULL_KEY_A)) {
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
            this.estSize = ObjObjLongLinearProbingHashPairMap.this.size;
            return this.limitCap = ObjObjLongLinearProbingHashPairMap.this.keyTable.length;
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
            for (final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable; idxL < currLimit; idxL++) {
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
            for (final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable; idxL < currLimit; idxL++) {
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
            return this.limitCap < 0 || this.estSize == ObjObjLongLinearProbingHashPairMap.this.size ? Spliterator.SIZED : 0;
        }
    }

    protected class FirstKeyIterator extends MapIterator<Consumer<? super L>> implements Iterator<L> {
        public L next() {
            return (L) ObjObjLongLinearProbingHashPairMap.this.keyTable[this.nextPos()];
        }

        protected void consumerProxy(Consumer<? super L> action, L keyA, int pos) {
            action.accept(keyA);
        }
    }

    protected class SecondKeyIterator extends MapIterator<Consumer<? super R>> implements Iterator<R> {
        public R next() {
            return (R) ObjObjLongLinearProbingHashPairMap.this.keyTable[this.nextPos() + 1];
        }

        protected void consumerProxy(Consumer<? super R> action, L keyA, int pos) {
            action.accept((R) ObjObjLongLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }
    }

    protected class ValueIterator extends MapIterator<LongConsumer> implements LongIterator {
        public long nextLong() {
            return ObjObjLongLinearProbingHashPairMap.this.valueTable[this.nextPos() >>> 1];
        }

        protected void consumerProxy(LongConsumer action, L keyA, int pos) {
            action.accept(ObjObjLongLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }
    }

    protected class MapEntryIterator extends MapIterator<Consumer<? super ObjObjLongPairMap.PairEntry<L, R>>> implements Iterator<ObjObjLongPairMap.PairEntry<L, R>> {
        public ObjObjLongPairMap.PairEntry<L, R> next() {
            return new Node(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action, L keyA, int pos) {
            action.accept(new Node(pos));
        }
    }

    protected class MapEntryViewIterator extends MapIterator<Consumer<? super ObjObjLongPairMap.PairEntry<L, R>>> implements Iterator<ObjObjLongPairMap.PairEntry<L, R>> {
        protected final Node tmpEntry = new Node();

        public ObjObjLongPairMap.PairEntry<L, R> next() {
            return this.tmpEntry.update(this.nextPos());
        }

        protected void consumerProxy(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action, L keyA, int pos) {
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
            action.accept((R) ObjObjLongLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }
    }

    protected class ValueSpliterator extends MapSpliterator<LongConsumer, LongSpliterator> implements LongSpliterator {
        protected ValueSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected LongSpliterator splitProxy(int index, int limitCap, int estSize) {
            return new ValueSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(LongConsumer action, L keyA, int pos) {
            action.accept(ObjObjLongLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjLongLinearProbingHashPairMap.this.size ? Spliterator.SIZED : 0) | Spliterator.NONNULL;
        }
    }

    protected class MapEntrySpliterator extends MapSpliterator<Consumer<? super ObjObjLongPairMap.PairEntry<L, R>>, Spliterator<ObjObjLongPairMap.PairEntry<L, R>>> implements Spliterator<ObjObjLongPairMap.PairEntry<L, R>> {
        protected MapEntrySpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<ObjObjLongPairMap.PairEntry<L, R>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntrySpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action, L keyA, int pos) {
            action.accept(new Node(pos));
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjLongLinearProbingHashPairMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class MapEntryViewSpliterator extends MapSpliterator<Consumer<? super ObjObjLongPairMap.PairEntry<L, R>>, Spliterator<ObjObjLongPairMap.PairEntry<L, R>>> implements Spliterator<ObjObjLongPairMap.PairEntry<L, R>> {
        protected final Node tmpEntry = new Node();

        protected MapEntryViewSpliterator(int index, int limitCap, int estSize) {
            super(index, limitCap, estSize);
        }

        protected Spliterator<ObjObjLongPairMap.PairEntry<L, R>> splitProxy(int index, int limitCap, int estSize) {
            return new MapEntryViewSpliterator(index, limitCap, estSize);
        }

        protected void consumerProxy(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action, L keyA, int pos) {
            action.accept(this.tmpEntry.update(pos));
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ObjObjLongLinearProbingHashPairMap.this.size ? Spliterator.SIZED : 0) | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }

    protected class FirstKeyCollection extends AbstractObjCollection<L> {
        public void resize(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLongLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return ObjObjLongLinearProbingHashPairMap.this.containsFirstKey(o);
        }

        public boolean removeElement(Object o) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return false;

            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                Object currKeyA;
                if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A) && Objects.equals(o, currKeyA)) {
                    ObjObjLongLinearProbingHashPairMap.this.removeAndShift(keyL, pos);
                    ObjObjLongLinearProbingHashPairMap.this.checkAutoShrink();
                }
            }
            return false;
        }

        public void forEach(Consumer<? super L> action) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return;

            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                final Object currKeyA;
                if ((currKeyA = keyL[pos]) != ((L) NULL_KEY_A)) {
                    action.accept((L) currKeyA);
                }
            }
        }

        public boolean removeIf(@NotNull Predicate<? super L> filter) {
            return ObjObjLongLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> filter.test(l_t));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjLongLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> !c.contains(l_t));
        }

        public int capacity() {
            return ObjObjLongLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjLongLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjLongLinearProbingHashPairMap.this.size;
        }

        public Iterator<L> iterator() {
            return new FirstKeyIterator();
        }

        public Spliterator<L> spliterator() {
            return new FirstKeySpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjLongLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjLongLinearProbingHashPairMap.this.size], pos -> ObjObjLongLinearProbingHashPairMap.this.keyTable[pos]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(ObjObjLongLinearProbingHashPairMap.this.prepareArray(a), pos -> ObjObjLongLinearProbingHashPairMap.this.keyTable[pos]);
        }
    }

    protected class SecondKeyCollection extends AbstractObjCollection<R> {
        public void resize(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLongLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            return ObjObjLongLinearProbingHashPairMap.this.containsSecondKey(o);
        }

        public boolean removeElement(Object o) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return false;

            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A) && Objects.equals(o, keyL[pos + 1])) {
                    ObjObjLongLinearProbingHashPairMap.this.removeAndShift(keyL, pos);
                    ObjObjLongLinearProbingHashPairMap.this.checkAutoShrink();
                }
            }
            return false;
        }

        public void forEach(Consumer<? super R> action) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return;

            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A)) {
                    action.accept((R) keyL[pos + 1]);
                }
            }
        }

        public boolean removeIf(@NotNull Predicate<? super R> filter) {
            return ObjObjLongLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> filter.test(l_u));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjLongLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> !c.contains(l_u));
        }

        public int capacity() {
            return ObjObjLongLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjLongLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjLongLinearProbingHashPairMap.this.size;
        }

        public Iterator<R> iterator() {
            return new SecondKeyIterator();
        }

        public Spliterator<R> spliterator() {
            return new SecondKeySpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjLongLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjLongLinearProbingHashPairMap.this.size], pos -> ObjObjLongLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(ObjObjLongLinearProbingHashPairMap.this.prepareArray(a), pos -> ObjObjLongLinearProbingHashPairMap.this.keyTable[pos + 1]);
        }
    }

    protected class ValueCollection extends AbstractLongCollection {
        public void resize(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLongLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(long o) {
            return ObjObjLongLinearProbingHashPairMap.this.containsValue(o);
        }

        public boolean removeElement(long o) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return false;

            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            final long[] valueL = ObjObjLongLinearProbingHashPairMap.this.valueTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A) && o == valueL[pos >>> 1]) {
                    ObjObjLongLinearProbingHashPairMap.this.removeAndShift(keyL, pos);
                    ObjObjLongLinearProbingHashPairMap.this.checkAutoShrink();
                }
            }
            return false;
        }

        public void forEach(LongConsumer action) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return;

            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            final long[] valueL = ObjObjLongLinearProbingHashPairMap.this.valueTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A)) {
                    action.accept(valueL[pos >>> 1]);
                }
            }
        }

        public boolean removeIf(@NotNull LongPredicate filter) {
            return ObjObjLongLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> filter.test(l_v));
        }

        public boolean retainAll(@NotNull Collection<?> c) {
            return ObjObjLongLinearProbingHashPairMap.this.removeIf((l_t, l_u, l_v) -> !c.contains(l_v));
        }

        public int capacity() {
            return ObjObjLongLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjLongLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjLongLinearProbingHashPairMap.this.size;
        }

        public LongIterator iterator() {
            return new ValueIterator();
        }

        public LongSpliterator spliterator() {
            return new ValueSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjLongLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.clear(newCapacity);
        }

        public long[] toArrayRaw() {
            return ObjObjLongLinearProbingHashPairMap.this.valueToArray(ObjObjLongLinearProbingHashPairMap.this.newValueTable(ObjObjLongLinearProbingHashPairMap.this.size));
        }

        public long[] toArray(long[] a) {
            return ObjObjLongLinearProbingHashPairMap.this.valueToArray(ObjObjLongLinearProbingHashPairMap.this.prepareArray(a));
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjLongLinearProbingHashPairMap.this.size], pos -> ObjObjLongLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(ObjObjLongLinearProbingHashPairMap.this.prepareArray(a), pos -> ObjObjLongLinearProbingHashPairMap.this.valueTable[pos >>> 1]);
        }
    }

    protected class MapEntrySet extends AbstractObjSet<ObjObjLongPairMap.PairEntry<L, R>> implements EntrySetExt<ObjObjLongPairMap.PairEntry<L, R>> {
        protected final Node tmpEntry = new Node();

        public void resize(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.resize(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLongLinearProbingHashPairMap.this.reserve(newMaxSize);
        }

        public boolean contains(Object o) {
            if (!(o instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> entryCast = (PairMap.PairEntry<?, ?, ?>) o;
            final Object keyA = entryCast.getFirstKey(), keyB = entryCast.getSecondKey(), value = entryCast.getValue();
            if (!(value instanceof Long)) return false;
            final int pos = ObjObjLongLinearProbingHashPairMap.this.find(ObjObjLongLinearProbingHashPairMap.this.keyTable, keyA, keyB);
            return pos > -1 && Objects.equals(entryCast.getValue(), ObjObjLongLinearProbingHashPairMap.this.valueTable[pos]);
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> entryCast = (PairMap.PairEntry<?, ?, ?>) o;
            return ObjObjLongLinearProbingHashPairMap.this.remove(entryCast.getFirstKey(), entryCast.getSecondKey(), entryCast.getValue());
        }

        protected void forEachProxy(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action, IntFunction<ObjObjLongPairMap.PairEntry<L, R>> supplier) {
            final Object[] keyL = ObjObjLongLinearProbingHashPairMap.this.keyTable;
            final int capL = keyL.length;
            for (int pos = -2; (pos += 2) < capL;) {
                if (keyL[pos] != ((L) NULL_KEY_A)) {
                    action.accept(supplier.apply(pos));
                }
            }
        }

        public void forEach(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action) {
            this.forEachProxy(action, Node::new);
        }

        public void viewForEach(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action) {
            this.forEachProxy(action, this.tmpEntry::update);
        }

        public int capacity() {
            return ObjObjLongLinearProbingHashPairMap.this.capacity();
        }

        public int remaining() {
            return ObjObjLongLinearProbingHashPairMap.this.remaining();
        }

        public int size() {
            return ObjObjLongLinearProbingHashPairMap.this.size;
        }

        public Iterator<ObjObjLongPairMap.PairEntry<L, R>> iterator() {
            return new MapEntryIterator();
        }

        public Spliterator<ObjObjLongPairMap.PairEntry<L, R>> spliterator() {
            return new MapEntrySpliterator(0, -1, 0);
        }

        public Iterator<ObjObjLongPairMap.PairEntry<L, R>> viewIterator() {
            return new MapEntryViewIterator();
        }

        public Spliterator<ObjObjLongPairMap.PairEntry<L, R>> viewSpliterator() {
            return new MapEntryViewSpliterator(0, -1, 0);
        }

        public void clear() {
            ObjObjLongLinearProbingHashPairMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLongLinearProbingHashPairMap.this.clear(newCapacity);
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(new Object[ObjObjLongLinearProbingHashPairMap.this.size], Node::new);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLongLinearProbingHashPairMap.this.slotToArray(ObjObjLongLinearProbingHashPairMap.this.prepareArray(a), Node::new);
        }
    }
}
