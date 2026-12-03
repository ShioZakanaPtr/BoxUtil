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

import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.BiFunction;
import java.util.function.LongConsumer;

/**
 * A {@link io.github.shiozakanaptr.acext.api.collection.PairMap} implementation
 * backed by a linear-probing open-addressing hash table.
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
 * <p><b>Null handling:</b> This implementation does not support {@code null} as
 * a key. The same restriction applies to any primitive-key specialization of
 * this map, for which a {@code null} key is not representable in the first
 * place. Values may be handled according to the general null-handling policy
 * described in the base interfaces; consult the documentation of the specific
 * base interface {@link io.github.shiozakanaptr.acext.api.collection.MapExt}
 * for details on how {@code null} and primitive zero values are treated for
 * the value side.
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
    private static final long serialVersionUID = 0L;

    protected final static Object NULL_KEY_A = null;
    protected final static Object NULL_KEY_B = null;

    protected transient int threshold = 0;
    protected transient int posMask;
    protected int size = 0;
    protected final float loadFactor;
    protected long defVal = 0;
    protected final HashBehavior<L> hashBehaviorA;
    protected final HashBehavior<R> hashBehaviorB;
    protected transient int[] hashTable;
    protected transient L[] keyATable;
    protected transient R[] keyBTable;
    protected transient long[] valueTable;

    protected transient ObjCollection<L> firstKeyCollection = null;
    protected transient ObjCollection<R> secondKeyCollection = null;
    protected transient LongCollection valueCollection = null;
    protected transient EntrySetExt<ObjObjLongPairMap.PairEntry<L, R>> entrySet = null;

    protected L[] newKeyATable(int cap) {
        return (L[]) new Object[cap];
    }

    protected R[] newKeyBTable(int cap) {
        return (R[]) new Object[cap];
    }

    protected long[] newValueTable(int cap) {
        return new long[cap];
    }

    protected void checkKeys(Object keyA, Object keyB) {
        if (keyA == ((L) NULL_KEY_A) || keyB == ((R) NULL_KEY_B)) throw new NullPointerException();
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjLongLinearProbingHashPairMap(int initialCapacity, float loadFactor, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        final int capacity = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(initialCapacity, 2)));
        this.posMask = capacity - 1;
        this.loadFactor = InternalCollectionUtil.checkHashLoadFactor(loadFactor, 0.2f, 0.95f);
        this.hashBehaviorA = Objects.requireNonNull(firstHashBehavior);
        this.hashBehaviorB = Objects.requireNonNull(secondHashBehavior);
        this.hashTable = new int[capacity];
        this.keyATable = this.newKeyATable(capacity);
        this.keyBTable = this.newKeyBTable(capacity);
        this.valueTable = this.newValueTable(capacity);
        this.calculateThreshold();
    }

    /**
     * @param initialCapacity will auto conversion to <code>2^n</code> that greater than or equal to the value.
     * @param firstHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     * @param secondHashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjLongLinearProbingHashPairMap(int initialCapacity, final HashBehavior<L> firstHashBehavior, final HashBehavior<R> secondHashBehavior) {
        this(initialCapacity, HashContainer.DEFAULT_LOAD_FACTOR, firstHashBehavior, secondHashBehavior);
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
        this(Math.max(source.size(), 2), loadFactor, firstHashBehavior, secondHashBehavior);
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
        final int minSize = InternalCollectionUtil.getHashTableCapacity(this.size + 1, this.loadFactor),
                newTargetCap = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(newCapacity)),
                newCap = Math.max(minSize, Math.max(newTargetCap, 2));
        if (newCap == this.keyATable.length) return;

        final int newMask = newCap - 1, oldCap;
        final int[] newHash = new int[newCap], oldHash = this.hashTable;
        final L[] newKeyA = this.newKeyATable(newCap), oldKeyA = this.keyATable;
        final R[] newKeyB = this.newKeyBTable(newCap), oldKeyB = this.keyBTable;
        final long[] newValue = this.newValueTable(newCap), oldValue = this.valueTable;

        if (this.size > 0) {
            oldCap = oldKeyA.length;
            for (int i = 0; i < oldCap; i++) {
                final L currKeyA;
                if ((currKeyA = oldKeyA[i]) != ((L) NULL_KEY_A)) {
                    int pos = oldHash[i] & newMask;
                    while (newKeyA[pos] != ((L) NULL_KEY_A)) {
                        pos = (pos + 1) & newMask;
                    }
                    newHash[pos] = oldHash[i];
                    newKeyA[pos] = currKeyA;
                    newKeyB[pos] = oldKeyB[i];
                    newValue[pos] = oldValue[i];
                }
            }
        }

        this.posMask = newMask;
        this.hashTable = newHash;
        this.keyATable = newKeyA;
        this.keyBTable = newKeyB;
        this.valueTable = newValue;
        this.calculateThreshold();
    }

    public void reserve(int newMaxSize) {
        if (newMaxSize < 1) throw new IllegalArgumentException("Not a valid size: '" + newMaxSize + '\'');
        this.resize(InternalCollectionUtil.getHashTableCapacity(newMaxSize, this.loadFactor));
    }

    protected long removeAndShift(final L[] keyAL, final R[] keyBL, int currPos) {
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final long[] valueL = this.valueTable;
        final long result = valueL[currPos];
        keyAL[currPos] = ((L) NULL_KEY_A);
        keyBL[currPos] = ((R) NULL_KEY_B);
        valueL[currPos] = 0;
        this.size--;

        final int maskL = this.posMask;
        L currKeyA;
        for (int holePos = currPos, nextPos = holePos, dist = 1; (currKeyA = keyAL[nextPos = (nextPos + 1) & maskL]) != ((L) NULL_KEY_A); dist++) {
            if (((nextPos - (behaviorA.mix(behaviorA.hashing(currKeyA), this.hashBehaviorB.hashing(keyBL[nextPos])) & maskL)) & maskL) >= dist) {
                keyAL[holePos] = currKeyA;
                keyAL[nextPos] = ((L) NULL_KEY_A);
                keyBL[holePos] = keyBL[nextPos];
                keyBL[nextPos] = ((R) NULL_KEY_B);
                valueL[holePos] = valueL[nextPos];
                valueL[nextPos] = 0;
                holePos = nextPos;
                dist = 0;
            }
        }
        return result;
    }

    protected void checkExpand() {
        if (++this.size >= this.threshold) this.resize(InternalCollectionUtil.expandHashArray(this.keyATable.length));
    }

    protected int getHash(final Object keyA, final Object keyB) {
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        return behaviorA.mix(behaviorA.hashing(keyA), this.hashBehaviorB.hashing(keyB));
    }

    protected int find(int hash, final Object keyA, final Object keyB) {
        final int maskL = this.posMask;
        final int[] hashL = this.hashTable;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        int pos = hash;
        for (L currKeyA; (currKeyA = keyAL[pos &= maskL]) != ((L) NULL_KEY_A); pos++) {
            if (hash == hashL[pos] && this.hashBehaviorA.equals(keyA, currKeyA) && this.hashBehaviorB.equals(keyB, keyBL[pos])) {
                return pos;
            }
        }
        return ~pos;
    }

    protected long insert(int pos, int hash, final L keyA, final R keyB, final long value) {
        final int realPos = ~pos;
        this.hashTable[realPos] = hash;
        this.keyATable[realPos] = keyA;
        this.keyBTable[realPos] = keyB;
        this.valueTable[realPos] = value;
        this.checkExpand();
        return value;
    }

    public long getRaw(Object keyA, Object keyB) {
        this.checkKeys(keyA, keyB);
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask, hash;
        final int[] hashL = this.hashTable;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        L currKeyA;
        for (int pos = hash = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)); (currKeyA = keyAL[pos &= maskL]) != ((L) NULL_KEY_A); pos++) {
            if (hash == hashL[pos] && behaviorA.equals(keyA, currKeyA) && behaviorB.equals(keyB, keyBL[pos])) return this.valueTable[pos];
        }
        return this.defVal;
    }

    public long getOrDefault(Object keyA, Object keyB, long defaultValue) {
        this.checkKeys(keyA, keyB);
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask, hash;
        final int[] hashL = this.hashTable;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        L currKeyA;
        for (int pos = hash = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)); (currKeyA = keyAL[pos &= maskL]) != ((L) NULL_KEY_A); pos++) {
            if (hash == hashL[pos] && behaviorA.equals(keyA, currKeyA) && behaviorB.equals(keyB, keyBL[pos])) return this.valueTable[pos];
        }
        return defaultValue;
    }

    public long put(L keyA, R keyB, long value) {
        this.checkKeys(keyA, keyB);
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask, hash;
        final int[] hashL = this.hashTable;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        int pos = hash = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB));
        for (L currKeyA; (currKeyA = keyAL[pos &= maskL]) != ((L) NULL_KEY_A); pos++) {
            if (hash == hashL[pos] && behaviorA.equals(keyA, currKeyA) && behaviorB.equals(keyB, keyBL[pos])) {
                final long[] valueL;
                final long oldValue = (valueL = this.valueTable)[pos];
                valueL[pos] = value;
                return oldValue;
            }
        }
        hashL[pos] = hash;
        keyAL[pos] = keyA;
        keyBL[pos] = keyB;
        this.valueTable[pos] = value;
        this.checkExpand();
        return this.defVal;
    }

    public long putIfAbsent(L keyA, R keyB, long value) {
        this.checkKeys(keyA, keyB);
        final int pos, hash;
        if ((pos = this.find(hash = this.getHash(keyA, keyB), keyA, keyB)) < 0) {
            this.insert(pos, hash, keyA, keyB, value);
            return this.defVal;
        }
        final long[] valueL;
        if ((valueL = this.valueTable)[pos] != 0) return valueL[pos];
        valueL[pos] = value;
        return 0;
    }

    public long removeRaw(Object keyA, Object keyB) {
        this.checkKeys(keyA, keyB);
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask, hash;
        final int[] hashL = this.hashTable;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        L currKeyA;
        for (int pos = hash = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)); (currKeyA = keyAL[pos &= maskL]) != ((L) NULL_KEY_A); pos++) {
            if (hash == hashL[pos] && behaviorA.equals(keyA, currKeyA) && behaviorB.equals(keyB, keyBL[pos])) return this.removeAndShift(keyAL, keyBL, pos);
        }
        return this.defVal;
    }

    public boolean remove(Object keyA, Object keyB, long value) {
        this.checkKeys(keyA, keyB);
        final int pos;
        if ((pos = this.find(this.getHash(keyA, keyB), keyA, keyB)) > -1 && value == this.valueTable[pos]) {
            this.removeAndShift(this.keyATable, this.keyBTable, pos);
            return true;
        }
        return false;
    }

    public long replace(L keyA, R keyB, long value) {
        this.checkKeys(keyA, keyB);
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask, hash;
        final int[] hashL = this.hashTable;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        L currKeyA;
        for (int pos = hash = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB)); (currKeyA = keyAL[pos &= maskL]) != ((L) NULL_KEY_A); pos++) {
            if (hash == hashL[pos] && behaviorA.equals(keyA, currKeyA) && behaviorB.equals(keyB, keyBL[pos])) {
                final long[] valueL;
                final long result = (valueL = this.valueTable)[pos];
                valueL[pos] = value;
                return result;
            }
        }
        return this.defVal;
    }

    public boolean replace(L keyA, R keyB, long oldValue, long newValue) {
        this.checkKeys(keyA, keyB);
        final int pos;
        final long[] valueL = this.valueTable;
        if ((pos = this.find(this.getHash(keyA, keyB), keyA, keyB)) > -1 && oldValue == valueL[pos]) {
            valueL[pos] = newValue;
            return true;
        }
        return false;
    }

    public long computeIfAbsentRaw(L keyA, R keyB, BiFunction<? super L, ? super R, ? extends Long> mappingFunction) {
        this.checkKeys(keyA, keyB);
        final int pos, hash;
        if ((pos = this.find(hash = this.getHash(keyA, keyB), keyA, keyB)) > -1) return this.valueTable[pos];

        final Long newValue = mappingFunction.apply(keyA, keyB);
        if (newValue != null) {
            return this.insert(pos, hash, keyA, keyB, newValue);
        }
        return this.defVal;
    }

    public long computeIfPresent(L keyA, R keyB, ObjObjLongTeFunction<? super L, ? super R, ? extends Long> remappingFunction) {
        this.checkKeys(keyA, keyB);
        final int pos;
        if ((pos = this.find(this.getHash(keyA, keyB), keyA, keyB)) < 0) return this.defVal;

        final long[] valueL;
        final Long newValue = remappingFunction.apply(keyA, keyB, (valueL = this.valueTable)[pos]);
        if (newValue != null) {
            return valueL[pos] = newValue;
        }
        this.removeAndShift(this.keyATable, this.keyBTable, pos);
        return this.defVal;
    }

    public long compute(L keyA, R keyB, ObjObjLongTeFunction<? super L, ? super R, ? extends Long> remappingFunction) {
        this.checkKeys(keyA, keyB);
        final int pos, hash;
        final long[] valueL = this.valueTable;
        final Long newValue = remappingFunction.apply(keyA, keyB, (pos = this.find(hash = this.getHash(keyA, keyB), keyA, keyB)) < 0 ? 0 : valueL[pos]);
        if (newValue != null) {
            final long rawValue = newValue;
            return pos < 0 ? this.insert(pos, hash, keyA, keyB, rawValue) : (valueL[pos] = rawValue);
        }

        if (pos >= 0) this.removeAndShift(this.keyATable, this.keyBTable, pos);
        return this.defVal;
    }

    public long merge(L keyA, R keyB, long value, LongLongBiFunction<? extends Long> remappingFunction) {
        this.checkKeys(keyA, keyB);
        final int pos, hash;
        if ((pos = this.find(hash = this.getHash(keyA, keyB), keyA, keyB)) < 0) return this.insert(pos, hash, keyA, keyB, value);

        final long[] valueL;
        final Long newValue = remappingFunction.apply((valueL = this.valueTable)[pos], value);
        if (newValue != null) {
            return valueL[pos] = newValue;
        }
        this.removeAndShift(this.keyATable, this.keyBTable, pos);
        return this.defVal;
    }

    public long update(L keyA, R keyB, LongUnaryOperator updateFunction) {
        this.checkKeys(keyA, keyB);
        final int pos, hash;
        final long[] valueL = this.valueTable;
        final long newValue = updateFunction.apply((pos = this.find(hash = this.getHash(keyA, keyB), keyA, keyB)) < 0 ? this.defVal : valueL[pos]);
        return pos < 0 ? this.insert(pos, hash, keyA, keyB, newValue) : (valueL[pos] = newValue);
    }

    public long remapping(L keyA, R keyB, ObjObjLongTeFunction<? super L, ? super R, ? extends Pair<? extends L, ? extends R>> remappingFunction, LongLongBiFunction<? extends Long> mergeFunction) {
        this.checkKeys(keyA, keyB);
        final int pos;
        if ((pos = this.find(this.getHash(keyA, keyB), keyA, keyB)) < 0) return this.defVal;

        final long[] valueL;
        final long currValue;
        final Pair<? extends L, ? extends R> newKey = remappingFunction.apply(keyA, keyB, currValue = (valueL = this.valueTable)[pos]);
        final boolean sameKey = newKey != null && this.hashBehaviorA.equals(newKey.left(), keyA) && this.hashBehaviorB.equals(newKey.right(), keyB);

        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        final boolean nullNewKey = newKey == null || newKey.left() == ((L) NULL_KEY_A) || newKey.right() == ((R) NULL_KEY_B);
        if (nullNewKey || !sameKey) this.removeAndShift(keyAL, keyBL, pos);
        if (nullNewKey) return this.defVal;
        if (sameKey) return currValue;

        final int newPos, newHash;
        if ((newPos = this.find(newHash = this.getHash(newKey.left(), newKey.right()), newKey.left(), newKey.right())) < 0) return this.insert(newPos, newHash, newKey.left(), newKey.right(), currValue);

        final Long newValue = mergeFunction.apply(valueL[newPos], currValue);
        if (newValue != null) return valueL[newPos] = newValue;
        this.removeAndShift(keyAL, keyBL, newPos);
        return this.defVal;
    }

    public void swap(PairMap<L, R, Long> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof ObjObjLongLinearProbingHashPairMap<?, ?>) {
            final ObjObjLongLinearProbingHashPairMap<L, R> src = (ObjObjLongLinearProbingHashPairMap<L, R>) source;
            if (Objects.equals(src.hashBehaviorA, this.hashBehaviorA) && Objects.equals(src.hashBehaviorB, this.hashBehaviorB) && this.loadFactor == src.loadFactor) {
                this.clearMappingCollection();
                src.clearMappingCollection();

                final int currSize = this.size, srcSize = src.size,
                        currMask = this.posMask, srcMask = src.posMask,
                        currThreshold = this.threshold, srcThreshold = src.threshold;
                final int[] currHashA = this.hashTable, srcHashA = src.hashTable;
                final L[] currKeyA = this.keyATable, srcKeyA = src.keyATable;
                final R[] currKeyB = this.keyBTable, srcKeyB = src.keyBTable;
                final long[] currValue = this.valueTable, srcValue = src.valueTable;

                src.size = currSize;
                src.posMask = currMask;
                src.threshold = currThreshold;
                src.hashTable = currHashA;
                src.keyATable = currKeyA;
                src.keyBTable = currKeyB;
                src.valueTable = currValue;
                this.size = srcSize;
                this.posMask = srcMask;
                this.threshold = srcThreshold;
                this.hashTable = srcHashA;
                this.keyATable = srcKeyA;
                this.keyBTable = srcKeyB;
                this.valueTable = srcValue;
                return;
            }
        }
        if (this.isEmpty()) {
            this.putAll(source);
            source.clear();
        } else {
            final int capL;
            final L[] oldKeyAL, keyAL = Arrays.copyOf(oldKeyAL = this.keyATable, capL = oldKeyAL.length);
            final R[] keyBL = Arrays.copyOf(this.keyBTable, capL);
            final long[] valueL = Arrays.copyOf(this.valueTable, capL);

            this.clear();
            this.putAll(source);
            source.clear();
            for (int pos = 0; pos < capL; pos++) {
                final L currKeyA;
                if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A)) {
                    source.put(currKeyA, keyBL[pos], valueL[pos]);
                }
            }
        }
    }

    public boolean swapAt(L fromA, R fromB, L toA, R toB) {
        this.checkKeys(fromA, fromB);
        this.checkKeys(toA, toB);
        final int posA, hashA = this.getHash(fromA, fromB);
        if ((posA = this.find(hashA, fromA, fromB)) < 0) return false;
        final int posB, hashB = this.getHash(toA, toB);
        if ((posB = this.find(hashB, toA, toB)) < 0) return false;

        final long[] valueL = this.valueTable;
        final long tmpValue = valueL[posA];
        valueL[posA] = valueL[posB];
        valueL[posB] = tmpValue;
        return true;
    }

    public boolean containsKey(Object keyA, Object keyB) {
        this.checkKeys(keyA, keyB);
        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        final HashBehavior<R> behaviorB = this.hashBehaviorB;
        final int maskL = this.posMask, hash = behaviorA.mix(behaviorA.hashing(keyA), behaviorB.hashing(keyB));
        final int[] hashL = this.hashTable;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        int pos = hash;
        for (L currKeyA; (currKeyA = keyAL[pos &= maskL]) != ((L) NULL_KEY_A); pos++) {
            if (hash == hashL[pos] && behaviorA.equals(keyA, currKeyA) && behaviorB.equals(keyB, keyBL[pos])) {
                return true;
            }
        }
        return false;
    }

    public boolean containsFirstKey(Object keyA) {
        if (keyA == ((L) NULL_KEY_A)) throw new NullPointerException();
        if (this.isEmpty()) return false;

        final L[] keyAL = this.keyATable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            final L currKeyA;
            if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A) && Objects.equals(keyA, currKeyA)) return true;
        }
        return false;
    }

    public boolean containsSecondKey(Object keyB) {
        if (keyB == ((R) NULL_KEY_B)) throw new NullPointerException();
        if (this.isEmpty()) return false;

        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            if (keyAL[pos] != ((L) NULL_KEY_A) && Objects.equals(keyB, keyBL[pos])) return true;
        }
        return false;
    }

    public boolean containsValue(long value) {
        if (this.isEmpty()) return false;

        final L[] keyAL = this.keyATable;
        final long[] valueL = this.valueTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            if (keyAL[pos] != ((L) NULL_KEY_A) && value == valueL[pos]) return true;
        }
        return false;
    }

    public void forEach(ObjObjLongTeConsumer<? super L, ? super R> action) {
        if (this.isEmpty()) return;

        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        final long[] valueL = this.valueTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            final L currKeyA;
            if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A)) {
                action.accept(currKeyA, keyBL[pos], valueL[pos]);
            }
        }
    }

    public void replaceAll(ObjObjLongTeOperator<? super L, ? super R> function) {
        if (this.isEmpty()) return;

        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        final long[] valueL = this.valueTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            final L currKeyA;
            if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A)) {
                valueL[pos] = function.apply(currKeyA, keyBL[pos], valueL[pos]);
            }
        }
    }

    public void putAll(PairMap<? extends L, ? extends R, ? extends Long> m) {
        if (m == this || m.isEmpty()) return;
        if (m.size() >= this.remaining()) this.reserve(this.size + m.size() + 1);
        if (m instanceof ObjObjLongLinearProbingHashPairMap<?, ?>) {
            final ObjObjLongLinearProbingHashPairMap<?, ?> cast = (ObjObjLongLinearProbingHashPairMap<?, ?>) m;
            final L[] keyAL = (L[]) cast.keyATable;
            final R[] keyBL = (R[]) cast.keyBTable;
            final long[] valueL = cast.valueTable;
            final int capL = cast.keyATable.length;
            for (int pos = 0; pos < capL; pos++) {
                final L currKeyA;
                if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A)) {
                    this.put(currKeyA, keyBL[pos], valueL[pos]);
                }
            }
        } else m.forEach(this::put);
    }

    private void calculateThreshold() {
        this.threshold = InternalCollectionUtil.getHashTableThreshold(this.keyATable.length, this.loadFactor, false);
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
        return this.keyATable.length;
    }

    public int remaining() {
        return this.threshold - this.size;
    }

    public float getLoadFactor() {
        return this.loadFactor;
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
        final ObjCollection<L> result;
        if ((result = this.firstKeyCollection) != null) return result;
        return this.firstKeyCollection = new FirstKeyCollection();
    }

    public ObjCollection<R> secondKeyCollection() {
        final ObjCollection<R> result;
        if ((result = this.secondKeyCollection) != null) return result;
        return this.secondKeyCollection = new SecondKeyCollection();
    }

    public LongCollection valueCollection() {
        final LongCollection result;
        if ((result = this.valueCollection) != null) return result;
        return this.valueCollection = new ValueCollection();
    }

    public EntrySetExt<ObjObjLongPairMap.PairEntry<L, R>> entrySetRaw() {
        final EntrySetExt<ObjObjLongPairMap.PairEntry<L, R>> result;
        if ((result = this.entrySet) != null) return result;
        return this.entrySet = new MapEntrySet();
    }

    public int[] hashTable() {
        return this.hashTable;
    }

    public L[] keyATable() {
        return this.keyATable;
    }

    public R[] keyBTable() {
        return this.keyBTable;
    }

    public long[] valueTable() {
        return this.valueTable;
    }

    public void clear() {
        if (this.isEmpty()) return;
        this.size = 0;
        this.clearMappingCollection();
        Arrays.fill(this.hashTable, 0);
        Arrays.fill(this.keyATable, ((L) NULL_KEY_A));
        Arrays.fill(this.keyBTable, ((R) NULL_KEY_B));
        this.calculateThreshold();
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final int newCap = InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2));
        if (newCap == this.keyATable.length) {
            this.clear();
        } else {
            this.posMask = newCap - 1;
            this.size = 0;
            this.clearMappingCollection();
            this.hashTable = new int[newCap];
            this.keyATable = this.newKeyATable(newCap);
            this.keyBTable = this.newKeyBTable(newCap);
            this.valueTable = this.newValueTable(newCap);
            this.calculateThreshold();
        }
    }

    public int hashCode() {
        if (this.isEmpty()) return 0;

        int result = 0;
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        final long[] valueL = this.valueTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            final L currKeyA;
            if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A)) {
                result += Objects.hashCode(currKeyA) ^ Objects.hashCode(keyBL[pos]) ^ Long.hashCode(valueL[pos]);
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
                    final L[] srcKeyAL = (L[]) cast.keyATable;
                    final R[] srcKeyBL = (R[]) cast.keyBTable;
                    final long[] currValueL = this.valueTable, srcValueL = cast.valueTable;

                    final int capacity = srcKeyAL.length;
                    for (int srcPos = 0; srcPos < capacity; srcPos++) {
                        final L srcKeyA;
                        if ((srcKeyA = srcKeyAL[srcPos]) != ((L) NULL_KEY_A)) {
                            final R srcKeyB = srcKeyBL[srcPos];
                            final int currPos = this.find(this.getHash(srcKeyA, srcKeyB), srcKeyA, srcKeyB);
                            if (currPos < 0) return false;

                            final long currValue = currValueL[currPos], srcValue = srcValueL[srcPos];
                            if (srcValue != currValue) return false;
                        }
                    }
                    return true;
                } else {
                    final long[] currValueL = this.valueTable;
                    for (PairMap.PairEntry<?, ?, ?> entry : castMap.entrySet()) {
                        final L srcKeyA = (L) entry.getFirstKey();
                        final R srcKeyB = (R) entry.getSecondKey();
                        final Long srcValue = (Long) entry.getValue();
                        final int currPos = this.find(this.getHash(srcKeyA, srcKeyB), srcKeyA, srcKeyB);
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
        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        final long[] valueL = this.valueTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            final L currKeyA;
            if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A)) {
                final R currKeyB;
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append('[').append(currKeyA != this ? currKeyA : "(this Map)")
                        .append(',').append(' ')
                        .append((currKeyB = keyBL[pos]) != this ? currKeyB : "(this Map)")
                        .append(']')
                        .append('=')
                        .append(valueL[pos]);
            }
        }
        sb.append('}');
        return sb.toString();
    }

    protected void clearMappingCollection() {
        this.firstKeyCollection = null;
        this.secondKeyCollection = null;
        this.valueCollection = null;
        this.entrySet = null;
    }

    public Object clone() {
        ObjObjLongLinearProbingHashPairMap<L, R> result;
        try {
            result = (ObjObjLongLinearProbingHashPairMap<L, R>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        final int srcLen = this.keyATable.length;
        result.hashTable = new int[srcLen];
        result.keyATable = result.newKeyATable(srcLen);
        result.keyBTable = result.newKeyBTable(srcLen);
        result.valueTable = result.newValueTable(srcLen);
        result.clearMappingCollection();
        System.arraycopy(this.hashTable, 0, result.hashTable, 0, srcLen);
        System.arraycopy(this.keyATable, 0, result.keyATable, 0, srcLen);
        System.arraycopy(this.keyBTable, 0, result.keyBTable, 0, srcLen);
        System.arraycopy(this.valueTable, 0, result.valueTable, 0, srcLen);
        return result;
    }

    private void writeObject(java.io.ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        if (this.isEmpty()) return;

        final L[] keyAL = this.keyATable;
        final R[] keyBL = this.keyBTable;
        final long[] valueL = this.valueTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            final L currKeyA;
            if ((currKeyA = keyAL[pos]) != ((L) NULL_KEY_A)) {
                out.writeObject(currKeyA);
                out.writeObject(keyBL[pos]);
                out.writeLong(valueL[pos]);
            }
        }
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehaviorA);
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehaviorB);
        InternalCollectionUtil.SerialCheck.ioCheckHashLoadFactor(this.loadFactor, 0.2f, 0.95f);
        InternalCollectionUtil.SerialCheck.ioCheckSize(this.size, 0, HashContainer.MAXIMUM_CAPACITY);
        final int capacity = InternalCollectionUtil.SerialCheck.ioGetHashTableCapacity(this.size, this.loadFactor, HashContainer.MAXIMUM_CAPACITY);
        final int maskL = this.posMask = capacity - 1;
        this.clearMappingCollection();
        final int[] hashL = this.hashTable = new int[capacity];
        final L[] keyAL = this.keyATable = this.newKeyATable(capacity);
        final R[] keyBL = this.keyBTable = this.newKeyBTable(capacity);
        final long[] valueL = this.valueTable = this.newValueTable(capacity);

        final HashBehavior<L> behaviorA = this.hashBehaviorA;
        for (int i = this.size; i-- > 0;) {
            final L currKeyA = (L) in.readObject();
            final R currKeyB = (R) in.readObject();
            final long currValue = in.readLong();

            final int hash = behaviorA.mix(behaviorA.hashing(currKeyA), this.hashBehaviorB.hashing(currKeyB));
            int pos = hash & maskL;
            L findEle;
            while ((findEle = keyAL[pos]) != ((L) NULL_KEY_A)) {
                if (behaviorA.equals(currKeyA, findEle)) InternalCollectionUtil.SerialCheck.ioCheckElementIsDuplicate(currKeyA);
                pos = (pos + 1) & maskL;
            }
            hashL[pos ] = hash;
            keyAL[pos] = currKeyA;
            keyBL[pos] = currKeyB;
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
        final L[] keyAL = this.keyATable;
        final long[] valueL = this.valueTable;
        final int capL = this.keyATable.length;
        for (int pos = 0; pos < capL; pos++) {
            if (keyAL[pos] != ((L) NULL_KEY_A)) a[idx++] = valueL[pos];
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
            return ObjObjLongLinearProbingHashPairMap.this.keyATable[this.pos];
        }

        public R getSecondKey() {
            return ObjObjLongLinearProbingHashPairMap.this.keyBTable[this.pos];
        }

        public long getValueRaw() {
            return ObjObjLongLinearProbingHashPairMap.this.valueTable[this.pos];
        }

        public long setValue(long newValue) {
            final int posL = this.pos;
            final long[] valueL = ObjObjLongLinearProbingHashPairMap.this.valueTable;
            final long oldValue = valueL[posL];
            valueL[posL] = newValue;
            return oldValue;
        }

        public String toString() {
            final int posL = this.pos;
            return "[" + ObjObjLongLinearProbingHashPairMap.this.keyATable[posL] + ", " + ObjObjLongLinearProbingHashPairMap.this.keyBTable[posL] + "]=" + ObjObjLongLinearProbingHashPairMap.this.valueTable[posL];
        }

        public int hashCode() {
            final int posL = this.pos;
            return Objects.hashCode(ObjObjLongLinearProbingHashPairMap.this.keyATable[posL]) ^ Objects.hashCode(ObjObjLongLinearProbingHashPairMap.this.keyBTable[posL]) ^ Long.hashCode(ObjObjLongLinearProbingHashPairMap.this.valueTable[posL]);
        }

        public boolean equals(Object obj) {
            if (obj == this) return true;

            if (!(obj instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> cast = (PairMap.PairEntry<?, ?, ?>) obj;
            final int posL = this.pos;
            return Objects.equals(ObjObjLongLinearProbingHashPairMap.this.keyATable[posL], cast.getFirstKey())
                    && Objects.equals(ObjObjLongLinearProbingHashPairMap.this.keyBTable[posL], cast.getFirstKey())
                    && Objects.equals(ObjObjLongLinearProbingHashPairMap.this.valueTable[posL], cast.getValue());
        }
    }

    protected abstract class MapIterator<C> {
        protected int posPre = -1;
        protected int pos = -1;
        protected int posNext = -1;

        protected MapIterator() {
            if (ObjObjLongLinearProbingHashPairMap.this.size > 0) {
                this.scanPos(ObjObjLongLinearProbingHashPairMap.this.keyATable, 0);
            }
        }

        protected void scanPos(final L[] keyAL, int start) {
            final int capL = keyAL.length;
            int findPos = -1, findPosNext = -1;
            for (int i = start; i < capL; i++) {
                if (keyAL[i] != ((L) NULL_KEY_A)) {
                    if (findPos < 0) findPos = i;
                    else {
                        findPosNext = i;
                        break;
                    }
                }
            }
            this.pos = findPos;
            this.posNext = findPosNext;
        }

        public boolean hasNext() {
            return this.pos > -1;
        }

        public int nextPos() {
            final int current;
            if ((current = this.pos) < 0) throw new NoSuchElementException();

            this.posPre = current;
            final int posL = this.pos = this.posNext;
            this.posNext = -1;

            final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable;
            if (posL > -1) {
                final int capL = keyAL.length;
                int i;
                for (i = posL + 1; i < capL; i++) {
                    if (keyAL[i] != ((L) NULL_KEY_A)) {
                        this.posNext = i;
                        break;
                    }
                }
            }
            return current;
        }

        public void remove() {
            final int posPreL;
            if ((posPreL = this.posPre) < 0) throw new IllegalStateException();

            final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable;
            ObjObjLongLinearProbingHashPairMap.this.removeAndShift(keyAL, ObjObjLongLinearProbingHashPairMap.this.keyBTable, posPreL);
            this.scanPos(keyAL, posPreL);
            this.posPre = -1;
        }

        protected abstract void consumerProxy(C action, L keyA, int pos);

        public void forEachRemaining(C action) {
            final int current;
            if ((current = this.pos) < 0) return;
            final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable;
            int i = current, findPre = this.posPre;
            for (final int capL = keyAL.length; i < capL; i++) {
                final L currKeyA;
                if ((currKeyA = keyAL[i]) != ((L) NULL_KEY_A)) {
                    this.consumerProxy(action, currKeyA, findPre = i);
                }
            }
            this.posPre = findPre;
            this.pos = -1;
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
            return this.limitCap = ObjObjLongLinearProbingHashPairMap.this.keyATable.length;
        }

        protected abstract S splitProxy(int index, int limitCap, int estSize);

        public S trySplit() {
            final int newLimit = this.getLimitCap(), newIndex = this.index, midIndex = (newIndex + newLimit) >>> 1;
            return newIndex < midIndex ? this.splitProxy(newIndex, this.index = midIndex, this.estSize >>>= 1) : null;
        }

        protected abstract void consumerProxy(C action, L keyA, int pos);

        public boolean tryAdvance(C action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index;
            for (final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable; idxL < currLimit; idxL++) {
                final L currKeyA;
                if ((currKeyA = keyAL[idxL]) != ((L) NULL_KEY_A)) {
                    this.consumerProxy(action, currKeyA, idxL);
                    this.index = idxL + 1;
                    return true;
                }
            }
            this.index = idxL;
            return false;
        }

        public void forEachRemaining(C action) {
            final int currLimit = this.getLimitCap();

            int idxL = this.index;
            for (final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable; idxL < currLimit; idxL++) {
                final L currKeyA;
                if ((currKeyA = keyAL[idxL]) != ((L) NULL_KEY_A)) this.consumerProxy(action, currKeyA, idxL);
            }
            this.index = idxL;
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
            return ObjObjLongLinearProbingHashPairMap.this.keyATable[this.nextPos()];
        }

        protected void consumerProxy(Consumer<? super L> action, L keyA, int pos) {
            action.accept(keyA);
        }
    }

    protected class SecondKeyIterator extends MapIterator<Consumer<? super R>> implements Iterator<R> {
        public R next() {
            return ObjObjLongLinearProbingHashPairMap.this.keyBTable[this.nextPos()];
        }

        protected void consumerProxy(Consumer<? super R> action, L keyA, int pos) {
            action.accept(ObjObjLongLinearProbingHashPairMap.this.keyBTable[pos]);
        }
    }

    protected class ValueIterator extends MapIterator<LongConsumer> implements LongIterator {
        public long nextLong() {
            return ObjObjLongLinearProbingHashPairMap.this.valueTable[this.nextPos()];
        }

        protected void consumerProxy(LongConsumer action, L keyA, int pos) {
            action.accept(ObjObjLongLinearProbingHashPairMap.this.valueTable[pos]);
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
            action.accept(ObjObjLongLinearProbingHashPairMap.this.keyBTable[pos]);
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
            action.accept(ObjObjLongLinearProbingHashPairMap.this.valueTable[pos]);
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

        public void forEach(Consumer<? super L> action) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return;

            final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable;
            for (final L currKeyA : keyAL) {
                if (currKeyA != ((L) NULL_KEY_A)) {
                    action.accept(currKeyA);
                }
            }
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

        public void forEach(Consumer<? super R> action) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return;

            final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable;
            final R[] keyBL = ObjObjLongLinearProbingHashPairMap.this.keyBTable;
            final int capL = keyAL.length;
            for (int pos = 0; pos < capL; pos++) {
                if (keyAL[pos] != ((L) NULL_KEY_A)) {
                    action.accept(keyBL[pos]);
                }
            }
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

        public void forEach(LongConsumer action) {
            if (ObjObjLongLinearProbingHashPairMap.this.isEmpty()) return;

            final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable;
            final long[] valueL = ObjObjLongLinearProbingHashPairMap.this.valueTable;
            final int capL = keyAL.length;
            for (int pos = 0; pos < capL; pos++) {
                if (keyAL[pos] != ((L) NULL_KEY_A)) {
                    action.accept(valueL[pos]);
                }
            }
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
            return ObjObjLongLinearProbingHashPairMap.this.containsKey(entryCast.getFirstKey(), entryCast.getSecondKey());
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof PairMap.PairEntry<?, ?, ?>)) return false;
            final PairMap.PairEntry<?, ?, ?> entryCast = (PairMap.PairEntry<?, ?, ?>) o;
            return ObjObjLongLinearProbingHashPairMap.this.remove(entryCast.getFirstKey(), entryCast.getSecondKey(), entryCast.getValue());
        }

        protected void forEachProxy(Consumer<? super ObjObjLongPairMap.PairEntry<L, R>> action, IntFunction<ObjObjLongPairMap.PairEntry<L, R>> supplier) {
            final L[] keyAL = ObjObjLongLinearProbingHashPairMap.this.keyATable;
            final int capL = keyAL.length;
            for (int pos = 0; pos < capL; pos++) {
                if (keyAL[pos] != ((L) NULL_KEY_A)) {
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
    }
}
