package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.*;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongIterator;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSpliterator;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjLongConcurrentMap;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjLongMap;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjSet;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.collection.longtype.AbstractLongCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.longtype.LongUnaryOperator;
import io.github.shiozakanaptr.acext.util.function.objecttype.*;
import org.jetbrains.annotations.NotNull;
import sun.misc.Unsafe;

import java.io.IOException;
import java.io.Serializable;
import java.io.StreamCorruptedException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.*;
import java.util.function.*;
import java.util.function.LongConsumer;

/**
 * A {@link java.util.concurrent.ConcurrentMap} implementation backed by a
 * linear-probing open-addressing hash table and based 64-bit hash,
 * partitioned into sub-map to support concurrent operations
 *
 * <p>This implementation divides its contents into shards, each of which
 * behaves as an independent linear-probing sub-map. Concurrent access is
 * therefore governed by the chosen sharding strategy, overall performance
 * depends largely on the number of shards and on the quality of the hashing
 * applied to keys. A higher shard count reduces contention, while poor hash
 * quality can concentrate contention on individual shards. The sub-map and
 * key addressing follows:
 *
 * <pre>
 * {@code
 * HashBehavior<K> behavior;
 * K key;
 * int mapTotalShards;
 * long hashedKey = behavior.hashing64(key);
 * int finallyHashForFindSubMap = (int) behavior.mix64(hashedKey, mapTotalShards);
 * int finallyHashForFindKey = Long.hashCode(hashedKey);
 * }
 * </pre>
 *
 * Note this implementation will not apply more additional hash mix to the
 * hashed key that hash behavior provided, caller should make sure the hash
 * behavior is dependable.</p>
 *
 * <p>If the caller can guarantee that concurrent modified to shards by
 * different threads do not interfere with one another, this map exposed some
 * full-lock-free methods to updates for the caller's workload follows:
 *
 * <ul>
 *   <li>{@link #getKeyHash} <em>(auxiliary method, thread
 *   independent)</em></li>
 *   <li>{@link #getSubMapIndex} <em>(auxiliary method, thread
 *   independent)</em></li>
 *   <li>{@link #putLockFree}</li>
 *   <li>{@link #putIfAbsentLockFree}</li>
 *   <li>{@link #removeLockFree}</li>
 *   <li>{@link #replaceLockFree}</li>
 *   <li>{@link #computeIfAbsentLockFree}</li>
 *   <li>{@link #computeIfPresentLockFree}</li>
 *   <li>{@link #computeLockFree}</li>
 *   <li>{@link #updateLockFree}</li>
 * </ul>
 *
 * For aforesaid methods, {@code getKeyHash} and {@code getSubMapIndex} is always
 * thread-safe even if they have calls at different threads, However, other all
 * the methods must cannot be mixed used to updates with standard thread-safe methods
 * that interface defines at same time.</p>
 *
 * <p>The sample usage for lock-free multi-threads write:
 *
 * <pre>
 * {@code
 * // 16 shards, 256 init-capacity for each shards, 0.75 load factor, fibonacci hasher
 * static LinearProbingShardConcurrentHashMap<K, V> map = new LinearProbingShardConcurrentHashMap<>(16, 256, 0.75f, HashBehaviorFactory.fibonacci());
 * static Queue<K> keySupplier = new ConcurrentLinkedQueue<>();
 * static Queue<V> valueSupplier = new ConcurrentLinkedQueue<>();
 *
 * class Writer implements Runnable {
 *     // have 16 shards, so range can be [0, 15], and might be have 16 writer threads
 *     // or here is a id set, etc.
 *     int threadID;
 *
 *     public void run() {
 *         K key = keySupplier.poll();
 *         if (key == null) return;
 *
 *         long hash = map.getKeyHash(key);
 *         int mapIdx = map.getSubMapIndex(hash);
 *         // for example, current `mapIdx` is this thread's job
 *         if (mapIdx == this.threadID) {
 *             map.putLockFree(mapIdx, hash, key, valueSupplier.poll());
 *         }
 *     }
 * }
 *
 * class Reader implements Runnable {
 *     public void run() {
 *         K someKey;
 *         // just using Map#get directly
 *         V someValue = map.get(someKey);
 *         // and then, consumes the 'someValue'
 *     }
 * }
 * }
 * </pre>
 *
 * <p>{@link Map#get(Object)} and {@link Map#getOrDefault(Object, Object)} are
 * completely lock-free. However, in some cases after an element is removed
 * (usually because of poor hash distribution), a querying thread observes that
 * a key has been moved and starts a backward search, which makes the lookup
 * path longer.
 *
 * <p>For the compute-family methods, namely {@code compute}, {@code computeIfAbsent},
 * {@code computeIfPresent}, {@code merge}, {@code update} and {@code remapping},
 * this implementation guarantees that the given function is invoked only once per
 * invocation. If the key has no mapping, or the mapped value is invalid for the
 * operation (as defined by the respective method), the function is not invoked at all.
 * While the function is invoked, update operations on the corresponding shard by other
 * threads are blocked, so the function should be short and simple.
 *
 * <p>Bulk operations and iterators may skip elements or consume the same
 * element more than once. Methods such as {@code forEach}, {@code replaceIf},
 * {@code removeIf} and the iterators cache only a single reference to the
 * internal storage before the operation starts, instead of creating a full
 * copy. If a resize takes place, there is no guarantee that the contents
 * observed for each shard are the most recent. In addition, if removals occur
 * concurrently during such an operation, the operation may observe skipped
 * elements or even obtain duplicate elements. To avoid this, callers must
 * ensure that no other thread performs removals while the operation is running,
 * or query a snapshot of this map instead.
 *
 * <p>For performance reasons, the values returned by methods such as
 * {@link #size()} are always weakly consistent. Such values are computed at
 * call time by querying each sub-map individually without locking and
 * aggregating the results, so concurrent modifications may cause the returned
 * value to differ from any single point-in-time state. If an exact, consistent
 * value is required, a snapshot of this map must be created and queried instead.
 *
 * <p>Depending on the shard count and key type, this map is able to hold more than
 * the {@link Integer#MAX_VALUE} of elements, about up to {@code 2^58}. The
 * corresponding {@code long} typed capacity and size properties are exposed
 * through {@link JumboContainer}; consult that interface for the relevant query methods.
 *
 * <p>Because of the sharding strategy, {@code resize()}, {@code reserve()} and
 * {@code clear(newCapacity)} called on the primary view are realized indirectly.
 * The supplied value is divided by the configured maximum number of shards to
 * obtain an average, and that average is passed to every non-null sub-map, which
 * then invokes the corresponding method on its own table. Methods on the projection
 * collections {@link #keySet()}, {@link #values()} and {@link #entrySet()} follow
 * the same rule.
 *
 * <p>The collections returned by view methods such as {@link #keySet()},
 * {@link #values()} and {@link #entrySet()} are not cached in dedicated fields,
 * so every call creates and returns a new object. Callers that depend on these
 * methods must cache the returned collection themselves to avoid allocating a
 * large number of short-lived objects across repeated calls.
 *
 * <p><b>Null handling:</b> This implementation does not support {@code null}
 * as a key. The same restriction applies to any primitive-key specialization of
 * this map, for which a {@code null} key is not representable in the first
 * place. Consult the documentation of the specific base interface {@link MapExt}
 * for details on how null and primitive zero values are treated for the key side.
 *
 * <p>This class is {@link Serializable}. The iteration order of its views is
 * determined by shard layout and probe sequences and is not guaranteed to be
 * stable across modifications.
 *
 * @param <K> the type of keys maintained by this map
 *
 * @see HashContainer
 * @see JumboContainer
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings("unchecked")
public class ObjLongLinearProbingShardConcurrentHashMap<K> implements ObjLongConcurrentMap<K>, HashContainer<K>, JumboContainer, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static int MAX_SHARDS = 1 << 30;
    protected final static Object NULL_SLOT = null;
    protected final static SubMap<Object> INIT_SUB = new SubMap<>();

    protected final static int DEFAULT_SHARDS = Runtime.getRuntime().availableProcessors() << 1;

    protected final static Unsafe UNSAFE;

    protected final static int SUBMAP_OFFSET;
    protected final static int SUBMAP_SHIFT;

    protected final static long SUB_MAP_FIELD;

    static {
        try {
            final Class<?> fieldClass = Class.forName("java.lang.reflect.Field", false, Class.class.getClassLoader());
            final MethodHandle get = MethodHandles.lookup().findVirtual(fieldClass, "get", MethodType.methodType(Object.class, Object.class));
            final MethodHandle setAccessible = MethodHandles.lookup().findVirtual(fieldClass, "setAccessible", MethodType.methodType(Void.TYPE, boolean.class));
            final Object f = Unsafe.class.getDeclaredField("theUnsafe");
            setAccessible.invoke(f, true);
            UNSAFE = (Unsafe) get.invoke(f, null);

            SUBMAP_OFFSET = UNSAFE.arrayBaseOffset(ObjLongLinearProbingShardConcurrentHashMap.SubMap[].class);
            final int subMapScale = UNSAFE.arrayIndexScale(ObjLongLinearProbingShardConcurrentHashMap.SubMap[].class);
            if ((subMapScale & (subMapScale - 1)) != 0) {
                throw new ExceptionInInitializerError("Sizeof error.");
            }
            SUBMAP_SHIFT = 31 - Integer.numberOfLeadingZeros(subMapScale);

            SUB_MAP_FIELD = UNSAFE.objectFieldOffset(ObjLongLinearProbingShardConcurrentHashMap.class.getDeclaredField("mapTable"));
        } catch (Throwable e) {
            throw new ExceptionInInitializerError("Unsafe init failed: " + e.getMessage());
        }
    }

    protected final int posMask;
    protected final int subMapInitSize;
    protected final float loadFactor;
    protected long defVal = 0;
    protected final HashBehavior<K> hashBehavior;
    protected transient SubMap<K>[] mapTable;

    protected K[] newTable(int initCap) {
        return (K[]) new Object[initCap];
    }

    protected long[] newValueTable(int initCap) {
        return new long[initCap];
    }

    protected static void checkKey(Object key) {
        if (key == null) throw new NullPointerException();
    }

    /**
     * @param shards the total sub-map numbers, will auto conversion to {@code 2^n} that greater than or equal to the value.
     * @param shardInitialCapacity the initial size for each sub-map, will auto conversion to {@code 2^n} that greater than or equal to the value.
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLongLinearProbingShardConcurrentHashMap(int shards, int shardInitialCapacity, float loadFactor, @NotNull final HashBehavior<K> hashBehavior) {
        if (shards < 2 || shards > MAX_SHARDS) throw new IllegalArgumentException("Illegal map shards '" + shards + "' over '" + MAX_SHARDS + '\'');
        final int shardsNum = InternalCollectionUtil.getCapacityPOT(shards);
        this.posMask = shardsNum - 1;
        this.subMapInitSize = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(Math.max(shardInitialCapacity, 2)));
        this.loadFactor = InternalCollectionUtil.checkHashLoadFactor(loadFactor, 0.2f, 0.95f);
        this.hashBehavior = hashBehavior;
        this.mapTable = (SubMap<K>[]) new SubMap<?>[shardsNum];
        UNSAFE.fullFence();
    }

    /**
     * @param shardInitialCapacity the initial size for each sub-map, will auto conversion to {@code 2^n} that greater than or equal to the value.
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     */
    public ObjLongLinearProbingShardConcurrentHashMap(int shardInitialCapacity, float loadFactor) {
        this(DEFAULT_SHARDS, shardInitialCapacity, loadFactor, HashBehaviorFactory.fibonacci());
    }

    public ObjLongLinearProbingShardConcurrentHashMap() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY, HashContainer.DEFAULT_LOAD_FACTOR);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLongLinearProbingShardConcurrentHashMap(@NotNull final Map<? extends K, ? extends Long> source, float loadFactor, @NotNull final HashBehavior<K> hashBehavior) {
        this(DEFAULT_SHARDS, source.size() / DEFAULT_SHARDS, loadFactor, hashBehavior);
        this.putAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjLongLinearProbingShardConcurrentHashMap(@NotNull final Map<? extends K, ? extends Long> source, final HashBehavior<K> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public ObjLongLinearProbingShardConcurrentHashMap(@NotNull final Map<? extends K, ? extends Long> source) {
        this(source, HashBehaviorFactory.fibonacci());
    }

    // ====================================
    // =============== aux ================
    // ====================================

    protected static int toIntLimit(long num) {
        return num > (long) Integer.MAX_VALUE ? Integer.MAX_VALUE : num < 0 ? 0 : (int) num;
    }

    protected int subMapIndex(final HashBehavior<K> behavior, long hash) {
        return ((int) behavior.mix64(hash, this.mapTable.length)) & this.posMask;
    }

    protected SubMap<K> subOpaque(int mapIdx) {
        final SubMap<K> result = this.mapTable[mapIdx];
        UNSAFE.loadFence();
        return result;
    }

    protected SubMap<K> subOpaque(final HashBehavior<K> behavior, long hash) {
        return this.subOpaque(this.subMapIndex(behavior, hash));
    }

    protected SubMap<K> subInit(int mapIdx, int initCap) {
        SubMap<K> result;
        while ((result = this.subOpaque(mapIdx)) == null || result == INIT_SUB) {
            if (result == INIT_SUB) {
                Thread.yield();
                continue;
            }
            if (UNSAFE.compareAndSwapObject(this, ((long) mapIdx << SUBMAP_SHIFT) + SUBMAP_OFFSET, null, INIT_SUB)) {
                UNSAFE.storeFence();
                return this.mapTable[mapIdx] = new SubMap<>(mapIdx, initCap, this);
            }
            Thread.yield();
        }
        return result;
    }

    protected SubMap<K> subInit(int mapIdx) {
        return this.subInit(mapIdx, this.subMapInitSize);
    }

    protected SubMap<K> subInit(final HashBehavior<K> behavior, long hash) {
        return this.subInit(this.subMapIndex(behavior, hash), this.subMapInitSize);
    }

    protected void subUpdate(final SubMap<K> newSubMap) {
        UNSAFE.storeFence();
        this.mapTable[newSubMap.mapIdx] = newSubMap;
    }

    protected static <K> K keyAcquire(final K[] keyL, int index) {
        final K result = keyL[index];
        UNSAFE.loadFence();
        return result;
    }

    protected static void keyRelease(final Object[] keyL, int index, Object key) {
        UNSAFE.storeFence();
        keyL[index] = key;
    }

    protected static long valueAcquire(final long[] valueL, int index) {
        final long result = valueL[index];
        UNSAFE.loadFence();
        return result;
    }

    protected static long valueRelease(final long[] valueL, int index, long value) {
        UNSAFE.storeFence();
        valueL[index] = value;
        return value;
    }

    protected static int fetchHash(long hash) {
        return Long.hashCode(hash);
    }

    // ====================================
    // ============ lock-free =============
    // ====================================

    /**
     * @return the hash value of given key
     */
    public long getKeyHash(@NotNull final Object key) {
        checkKey(key);
        return this.hashBehavior.hashing64(key);
    }

    /**
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @return the index of sub-map about given key hash value
     */
    public int getSubMapIndex(long keyHash) {
        return this.subMapIndex(this.hashBehavior, keyHash);
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#put(Object, Object)
     */
    public long putLockFree(int subMapIndex, long keyHash, @NotNull K key, long value) {
        checkKey(key);

        final SubMap<K> sub = this.subInit(subMapIndex);
        final int maskL = sub.posMask;
        final K[] keyL = sub.keyTable;

        int pos = fetchHash(keyHash);
        for (K currKey; (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); ++pos) {
            if (this.hashBehavior.equals(key, currKey)) {
                final long[] valueL;
                final long result = (valueL = sub.valueTable)[pos];
                return valueRelease(valueL, pos, value);
            }
        }
        sub.valueTable[pos] = value;
        keyRelease(keyL, pos, key);
        sub.checkExpand(keyL);
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#putIfAbsent(Object, Object)
     */
    public long putIfAbsentLockFree(int subMapIndex, long keyHash, @NotNull K key, long value) {
        checkKey(key);

        final SubMap<K> sub = this.subInit(subMapIndex);
        final K[] keyL;

        final int pos;
        if ((pos = sub.find(keyL = sub.keyTable, this.hashBehavior, key, fetchHash(keyHash))) < 0) {
            sub.insert(keyL, pos, key, value);
            return this.defVal;
        }
        return sub.valueTable[pos];
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#remove(Object)
     */
    public long removeLockFree(int subMapIndex, long keyHash, @NotNull Object key) {
        checkKey(key);

        final SubMap<K> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K currKey;
            for (int pos = fetchHash(keyHash); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); ++pos) {
                if (this.hashBehavior.equals(key, currKey)) {
                    return sub.removeAt(keyL, pos);
                }
            }
        }
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#remove(Object, Object)
     */
    public boolean removeLockFree(int subMapIndex, long keyHash, @NotNull Object key, long value) {
        checkKey(key);

        final SubMap<K> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final K[] keyL;
            final int pos;
            if ((pos = sub.find(keyL = sub.keyTable, this.hashBehavior, key, fetchHash(keyHash))) > -1 && value == sub.valueTable[pos]) {
                sub.removeAt(keyL, pos);
                return true;
            }
        }
        return false;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#replace(Object, Object)
     */
    public long replaceLockFree(int subMapIndex, long keyHash, @NotNull K key, long value) {
        checkKey(key);

        final SubMap<K> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K currKey;
            for (int pos = fetchHash(keyHash); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); ++pos) {
                if (this.hashBehavior.equals(key, currKey)) {
                    final long[] valueL;
                    final long result = (valueL = sub.valueTable)[pos];
                    valueRelease(valueL, pos, value);
                    return result;
                }
            }
        }
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#replace(Object, Object, Object)
     */
    public boolean replaceLockFree(int subMapIndex, long keyHash, @NotNull K key, long oldValue, long newValue) {
        checkKey(key);

        final SubMap<K> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final long[] valueL;
            final int pos;
            if ((pos = sub.find(sub.keyTable, this.hashBehavior, key, fetchHash(keyHash))) > -1 && oldValue == (valueL = sub.valueTable)[pos]) {
                valueRelease(valueL, pos, newValue);
                return true;
            }
        }
        return false;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#computeIfAbsent(Object, Function)
     */
    public long computeIfAbsentLockFree(int subMapIndex, long keyHash, K key, @NotNull Function<? super K, ? extends Long> mappingFunction) {
        checkKey(key);

        final SubMap<K> sub = this.subInit(subMapIndex);
        final int pos;
        final K[] keyL;
        if ((pos = sub.find(keyL = sub.keyTable, this.hashBehavior, key, fetchHash(keyHash))) > -1) return sub.valueTable[pos];

        final Long newValue = mappingFunction.apply(key);
        if (newValue != null) {
            return sub.insert(keyL, pos, key, newValue);
        }
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#computeIfPresent(Object, BiFunction)
     */
    public long computeIfPresentLockFree(int subMapIndex, long keyHash, K key, @NotNull ObjLongBiFunction<? super K, ? extends Long> remappingFunction) {
        checkKey(key);

        final SubMap<K> sub = this.subInit(subMapIndex);
        final int pos;
        final K[] keyL;
        if ((pos = sub.find(keyL = sub.keyTable, this.hashBehavior, key, fetchHash(keyHash))) < 0) return this.defVal;

        final long[] valueL;
        final Long newValue = remappingFunction.apply(key, (valueL = sub.valueTable)[pos]);
        if (newValue != null) {
            return valueRelease(valueL, pos, newValue);
        }
        sub.removeAt(keyL, pos);
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#compute(Object, BiFunction)
     */
    public long computeLockFree(int subMapIndex, long keyHash, K key, @NotNull ObjLongBiFunction<? super K, ? extends Long> remappingFunction) {
        checkKey(key);

        final SubMap<K> sub = this.subInit(subMapIndex);
        final int pos;
        final K[] keyL = sub.keyTable;
        final long[] valueL = sub.valueTable;
        final Long newValue = remappingFunction.apply(key, (pos = sub.find(keyL, this.hashBehavior, key, fetchHash(keyHash))) < 0 ? this.defVal : valueL[pos]);
        if (newValue != null) {
            final long rawValue = newValue;
            return pos < 0 ? sub.insert(keyL, pos, key, rawValue) : valueRelease(valueL, pos, rawValue);
        }

        if (pos > -1) {
            sub.removeAt(keyL, pos);
        }
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see MapExt#update(Object, Function)
     */
    public long updateLockFree(int subMapIndex, long keyHash, K key, @NotNull LongUnaryOperator updateFunction) {
        checkKey(key);

        final SubMap<K> sub = this.subInit(subMapIndex);
        final int pos;
        final K[] keyL;
        final long[] valueL = sub.valueTable;
        final long newValue = updateFunction.apply((pos = sub.find(keyL = sub.keyTable, this.hashBehavior, key, fetchHash(keyHash))) < 0
                ? this.defVal : valueL[pos]);
        return pos < 0 ? sub.insert(keyL, pos, key, newValue) : valueRelease(valueL, pos, newValue);
    }

    // ====================================
    // ============== impl ================
    // ====================================

    public void resize(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K>[] mapL = this.mapTable;
        final int splitCapacity = Math.max(newCapacity / mapL.length, 2);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.resize(splitCapacity);
        }
    }

    public void resize64(long newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K>[] mapL = this.mapTable;
        final int splitCapacity = (int) Math.min(Math.max(newCapacity / mapL.length, 2), HashContainer.MAXIMUM_CAPACITY);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.resize(splitCapacity);
        }
    }

    public void reserve(int newMaxSize) {
        if (newMaxSize < 0) throw new IllegalArgumentException();
        final SubMap<K>[] mapL = this.mapTable;
        final int splitSize = Math.max(newMaxSize / mapL.length, 2);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.reserve(splitSize);
        }
    }

    public void reserve64(long newMaxSize) {
        if (newMaxSize < 0) throw new IllegalArgumentException();
        final SubMap<K>[] mapL = this.mapTable;
        final int splitSize = (int) Math.min(Math.max(newMaxSize / mapL.length, 2), HashContainer.MAXIMUM_CAPACITY);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.reserve(splitSize);
        }
    }

    public void shrink() {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;
            sub.shrink();
        }
    }

    public long getRaw(@NotNull Object key) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        final SubMap<K> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return this.defVal;

        final int maskL = sub.posMask, castHash;
        final K[] keyL = sub.keyTable;
        K currKey;
        for (int pos = castHash = fetchHash(hash); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); ++pos) {
            if (behavior.equals(key, currKey)) {
                final long[] valueL = sub.valueTable;
                final long resultOri = valueAcquire(valueL, pos);
                final K oriKey;
                if ((oriKey = keyAcquire(keyL, pos)) == currKey) return resultOri;

                final long resultMov = valueAcquire(valueL, pos = (pos - 1) & maskL);
                final K movKey;
                if ((movKey = keyAcquire(keyL, pos)) == currKey) return resultMov;
                final long defValL = this.defVal;
                if (oriKey == ((K) NULL_SLOT) || movKey == ((K) NULL_SLOT)) return defValL;

                final int limit;
                return (pos = (pos - 1) & maskL) != (limit = ((castHash & maskL) - 1) & maskL) ?
                        sub.reversedGet(keyL, valueL, currKey, pos, limit, defValL) : defValL;
            }
        }
        return this.defVal;
    }

    public long getOrDefault(@NotNull Object key, long defaultValue) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        final SubMap<K> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return defaultValue;

        final int maskL = sub.posMask, castHash;
        final K[] keyL = sub.keyTable;
        K currKey;
        for (int pos = castHash = fetchHash(hash); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); ++pos) {
            if (behavior.equals(key, currKey)) {
                final long[] valueL = sub.valueTable;
                final long resultOri = valueAcquire(valueL, pos);
                final K oriKey;
                if ((oriKey = keyAcquire(keyL, pos)) == currKey) return resultOri;

                final long resultMov = valueAcquire(valueL, pos = (pos - 1) & maskL);
                final K movKey;
                if ((movKey = keyAcquire(keyL, pos)) == currKey) return resultMov;
                if (oriKey == ((K) NULL_SLOT) || movKey == ((K) NULL_SLOT)) return defaultValue;

                final int limit;
                return (pos = (pos - 1) & maskL) != (limit = ((castHash & maskL) - 1) & maskL) ?
                        sub.reversedGet(keyL, valueL, currKey, pos, limit, defaultValue) : defaultValue;
            }
        }
        return defaultValue;
    }

    public long put(@NotNull K key, long value) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                final long[] valueL = sub.valueTable;
                if (findKey != ((K) NULL_SLOT) && (
                        findKey == keyL[findPos] || key == keyL[findPos]
                                || findKey == keyL[findPos = (findPos - 1) & maskL] || key == keyL[findPos])) {
                    final long result = valueL[findPos];
                    valueRelease(valueL, findPos, value);
                    return result;
                }

                findPos = castHash;
                for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                    if (behavior.equals(key, currKey)) {
                        final long result = valueL[findPos];
                        valueRelease(valueL, findPos, value);
                        return result;
                    }
                }
                valueL[findPos] = value;
                keyRelease(keyL, findPos, key);
                sub.checkExpand(keyL);
            }
            return this.defVal;
        }
    }

    public long putIfAbsent(@NotNull K key, long value) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    final long[] valueL = sub.valueTable;
                    final long resultOri = valueAcquire(valueL, findPos);
                    if (keyAcquire(keyL, findPos) == currKey) {
                        return resultOri;
                    }

                    final long resultMov = valueAcquire(valueL, findPos = (findPos - 1) & maskL);
                    if (keyAcquire(keyL, findPos) == currKey) {
                        return resultMov;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                final long[] valueL = sub.valueTable;
                findPos = castHash;
                for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                    if (behavior.equals(key, currKey)) {
                        return valueL[findPos];
                    }
                }
                valueL[findPos] = value;
                keyRelease(keyL, findPos, key);
                sub.checkExpand(keyL);
            }
            return this.defVal;
        }
    }

    protected long in_replace(Object key, long value, boolean replaceMode, HashBehavior<K> behavior, long hash) {
        SubMap<K> sub;
        if ((sub = this.subOpaque(behavior, hash)) == null || sub == INIT_SUB) return this.defVal;
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    } else findPos = ~findPos;
                    break;
                }
            }

            if (findPos < 0 || findKey != ((K) NULL_SLOT)) {
                synchronized (sub) {
                    if (sub.nextMap != null) {
                        sub = sub.nextMap;
                        continue;
                    }

                    final long[] valueL = replaceMode ? sub.valueTable : null;
                    int realFindPos = findPos < 0 ? ~findPos : findPos;
                    if (findKey != ((K) NULL_SLOT) && (
                            findKey == keyL[realFindPos] || key == keyL[realFindPos]
                                    || findKey == keyL[realFindPos = (realFindPos - 1) & maskL] || key == keyL[realFindPos])) {
                        if (replaceMode) {
                            final long result = valueL[realFindPos];
                            valueRelease(valueL, realFindPos, value);
                            return result;
                        } else {
                            return sub.removeAt(keyL, realFindPos);
                        }
                    }

                    findPos = castHash;
                    for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                        if (behavior.equals(key, currKey)) {
                            if (replaceMode) {
                                final long result = valueL[findPos];
                                valueRelease(valueL, findPos, value);
                                return result;
                            } else {
                                return sub.removeAt(keyL, findPos);
                            }
                        }
                    }
                }
            }
            return this.defVal;
        }
    }

    protected boolean in_replaceMatch(Object key, long oldValue, long newValue, boolean replaceMode, HashBehavior<K> behavior, long hash) {
        SubMap<K> sub;
        if ((sub = this.subOpaque(behavior, hash)) == null || sub == INIT_SUB) return false;
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    } else findPos = ~findPos;
                    break;
                }
            }

            if (findPos < 0 || findKey != ((K) NULL_SLOT)) {
                synchronized (sub) {
                    if (sub.nextMap != null) {
                        sub = sub.nextMap;
                        continue;
                    }

                    final long[] valueL = sub.valueTable;
                    int realFindPos = findPos < 0 ? ~findPos : findPos;
                    if (findKey != ((K) NULL_SLOT) && (
                            findKey == keyL[realFindPos] || key == keyL[realFindPos]
                                    || findKey == keyL[realFindPos = (realFindPos - 1) & maskL] || key == keyL[realFindPos])) {
                        if (oldValue == valueL[realFindPos]) {
                            if (replaceMode) {
                                valueRelease(valueL, realFindPos, newValue);
                            } else {
                                sub.removeAt(keyL, realFindPos);
                            }
                            return true;
                        }
                        return false;
                    }

                    findPos = castHash;
                    for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                        if (behavior.equals(key, currKey)) {
                            if (oldValue == valueL[findPos]) {
                                if (replaceMode) {
                                    valueRelease(valueL, findPos, newValue);
                                } else {
                                    sub.removeAt(keyL, findPos);
                                }
                                return true;
                            }
                            return false;
                        }
                    }
                }
            }
            return false;
        }
    }

    public long removeRaw(@NotNull Object key) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replace(key, 0, false, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public boolean remove(@NotNull Object key, long value) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replaceMatch(key, value, 0, false, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public long replace(@NotNull K key, long value) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replace(key, value, true, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public boolean replace(@NotNull K key, long oldValue, long newValue) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replaceMatch(key, oldValue, newValue, true, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public long computeIfAbsentRaw(@NotNull K key, @NotNull Function<? super K, ? extends Long> mappingFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;
            final long[] valueL = sub.valueTable;

            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    final long resultOri = valueAcquire(valueL, findPos);
                    if (keyAcquire(keyL, findPos) == currKey) {
                        return resultOri;
                    }

                    final long resultMov = valueAcquire(valueL, findPos = (findPos - 1) & maskL);
                    if (keyAcquire(keyL, findPos) == currKey) {
                        return resultMov;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                findPos = castHash;
                for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                    if (behavior.equals(key, currKey)) {
                        return valueL[findPos];
                    }
                }

                final Long newValue = mappingFunction.apply(key);
                if (newValue != null) {
                    final long rawValue;
                    valueL[findPos] = rawValue = newValue;
                    keyRelease(keyL, findPos, key);
                    sub.checkExpand(keyL);
                    return rawValue;
                }
            }
            return this.defVal;
        }
    }

    public long computeIfPresent(@NotNull K key, @NotNull ObjLongBiFunction<? super K, ? extends Long> remappingFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return this.defVal;
        final int castHash = fetchHash(hash);


        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    } else findPos = ~findPos;
                    break;
                }
            }

            if (findPos < 0 || findKey != ((K) NULL_SLOT)) {
                synchronized (sub) {
                    if (sub.nextMap != null) {
                        sub = sub.nextMap;
                        continue;
                    }

                    final long[] valueL = sub.valueTable;
                    int realFindPos = findPos < 0 ? ~findPos : findPos;
                    if (findKey != ((K) NULL_SLOT) && (
                            findKey == keyL[realFindPos] || key == keyL[realFindPos]
                                    || findKey == keyL[realFindPos = (realFindPos - 1) & maskL] || key == keyL[realFindPos])) {
                        final Long newValue = remappingFunction.apply(key, valueL[realFindPos]);
                        if (newValue != null) {
                            return valueRelease(valueL, realFindPos, newValue);
                        }
                        sub.removeAt(keyL, realFindPos);
                        return this.defVal;
                    }

                    findPos = castHash;
                    for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                        if (behavior.equals(key, currKey)) {
                            final Long newValue = remappingFunction.apply(key, valueL[findPos]);
                            if (newValue != null) {
                                return valueRelease(valueL, findPos, newValue);
                            }
                            sub.removeAt(keyL, findPos);
                            return this.defVal;
                        }
                    }
                }
            }
            return this.defVal;
        }
    }

    public long compute(@NotNull K key, @NotNull ObjLongBiFunction<? super K, ? extends Long> remappingFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                final long[] valueL = sub.valueTable;
                if (findKey != ((K) NULL_SLOT) && (
                        findKey == keyL[findPos] || key == keyL[findPos]
                                || findKey == keyL[findPos = (findPos - 1) & maskL] || key == keyL[findPos])) {
                    final Long newValue = remappingFunction.apply(key, valueL[findPos]);
                    if (newValue != null) {
                        return valueRelease(valueL, findPos, newValue);
                    }
                    sub.removeAt(keyL, findPos);
                    return this.defVal;
                }

                findPos = castHash;
                for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                    if (behavior.equals(key, currKey)) {
                        final Long newValue = remappingFunction.apply(key, valueL[findPos]);
                        if (newValue != null) {
                            return valueRelease(valueL, findPos, newValue);
                        }
                        sub.removeAt(keyL, findPos);
                        return this.defVal;
                    }
                }

                final Long newValue = remappingFunction.apply(key, this.defVal);
                if (newValue != null) {
                    final long rawValue;
                    valueL[findPos] = rawValue = newValue;
                    keyRelease(keyL, findPos, key);
                    sub.checkExpand(keyL);
                    return rawValue;
                }
            }
            return this.defVal;
        }
    }

    protected long in_merge(K key, long value, LongLongBiFunction<? extends Long> remappingFunction, HashBehavior<K> behavior, boolean keepNull) {
        final long hash;
        SubMap<K> sub = this.subInit(behavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                final long[] valueL = sub.valueTable;
                if (findKey != ((K) NULL_SLOT) && (
                        findKey == keyL[findPos] || key == keyL[findPos]
                                || findKey == keyL[findPos = (findPos - 1) & maskL] || key == keyL[findPos])) {
                    final Long newValue = remappingFunction.apply(valueL[findPos], value);
                    if (newValue != null) {
                        return valueRelease(valueL, findPos, newValue);
                    }
                    sub.removeAt(keyL, findPos);
                    return this.defVal;
                }

                findPos = castHash;
                for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                    if (behavior.equals(key, currKey)) {
                        final Long newValue = remappingFunction.apply(valueL[findPos], value);
                        if (newValue != null) {
                            return valueRelease(valueL, findPos, newValue);
                        }
                        sub.removeAt(keyL, findPos);
                        return this.defVal;
                    }
                }
                valueL[findPos] = value;
                keyRelease(keyL, findPos, key);
                sub.checkExpand(keyL);
            }
            return value;
        }
    }

    public long merge(@NotNull K key, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction) {
        checkKey(key);
        return this.in_merge(key, value, remappingFunction, this.hashBehavior, false);
    }

    public long update(@NotNull K key, @NotNull LongUnaryOperator updateFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                final long[] valueL = sub.valueTable;
                if (findKey != ((K) NULL_SLOT) && (
                        findKey == keyL[findPos] || key == keyL[findPos]
                                || findKey == keyL[findPos = (findPos - 1) & maskL] || key == keyL[findPos])) {
                    return valueRelease(valueL, findPos, updateFunction.apply(valueL[findPos]));
                }

                findPos = castHash;
                for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                    if (behavior.equals(key, currKey)) {
                        return valueRelease(valueL, findPos, updateFunction.apply(valueL[findPos]));
                    }
                }
                final long newValue = updateFunction.apply(this.defVal);
                valueL[findPos] = newValue;
                keyRelease(keyL, findPos, key);
                sub.checkExpand(keyL);
                return newValue;
            }
        }
    }

    public long remapping(@NotNull K key, @NotNull ObjLongBiFunction<? super K, ? extends K> remappingFunction, @NotNull LongLongBiFunction<? extends Long> mergeFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return this.defVal;
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final K[] keyL = sub.keyTable;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, currKey)) {
                    if (keyAcquire(keyL, findPos) == currKey
                            || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                        findKey = currKey;
                    } else findPos = ~findPos;
                    break;
                }
            }

            if (findPos < 0 || findKey != ((K) NULL_SLOT)) {
                synchronized (sub) {
                    if (sub.nextMap != null) {
                        sub = sub.nextMap;
                        continue;
                    }

                    final long[] valueL = sub.valueTable;
                    int realFindPos = findPos < 0 ? ~findPos : findPos;
                    if (findKey != ((K) NULL_SLOT) && (
                            findKey == keyL[realFindPos] || key == keyL[realFindPos]
                                    || findKey == keyL[realFindPos = (realFindPos - 1) & maskL] || key == keyL[realFindPos])) {
                        final long currValue;
                        final K newKey = remappingFunction.apply(key, currValue = valueL[realFindPos]);
                        final boolean sameKey = behavior.equals(newKey, key);

                        if (newKey == null || !sameKey) sub.removeAt(keyL, realFindPos);
                        if (newKey == null) return this.defVal;
                        if (sameKey) return currValue;

                        return this.in_merge(newKey, currValue, mergeFunction, behavior, true);
                    }

                    findPos = castHash;
                    for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                        if (behavior.equals(key, currKey)) {
                            final long currValue;
                            final K newKey = remappingFunction.apply(key, currValue = valueL[findPos]);
                            final boolean sameKey = behavior.equals(newKey, key);

                            if (newKey == null || !sameKey) sub.removeAt(keyL, findPos);
                            if (newKey == null) return this.defVal;
                            if (sameKey) return currValue;

                            return this.in_merge(newKey, currValue, mergeFunction, behavior, true);
                        }
                    }
                }
            }
            return this.defVal;
        }
    }

    public void swap(@NotNull Map<K, Long> source) {
        final Map<K, Long> tmp = new ObjObjLinearProbingHashMap<>(source);
        source.clear();
        source.putAll(this);
        this.clear();
        this.putAll(tmp);
    }

    public boolean swapAt(@NotNull K from, @NotNull K to) {
        checkKey(from);
        checkKey(to);

        final HashBehavior<K> behavior;
        final long hashA, hashB;
        SubMap<K> subA, subB;
        if ((subA = this.subOpaque(behavior = this.hashBehavior, hashA = behavior.hashing64(from))) != null && subA != INIT_SUB
                && (subB = this.subOpaque(behavior, hashB = behavior.hashing64(to))) != null && subB != INIT_SUB) {
            while (true) {
                synchronized (subA) {
                    if (subA.nextMap != null) {
                        subA = subA.nextMap;
                        continue;
                    }

                    final int posA;
                    if ((posA = subA.find(subA.keyTable, behavior, from, fetchHash(hashA))) < 0) return false;

                    while (true) {
                        synchronized (subB) {
                            if (subB.nextMap != null) {
                                subB = subB.nextMap;
                                continue;
                            }

                            final int posB;
                            if ((posB = subB.find(subB.keyTable, behavior, from, fetchHash(hashB))) < 0) return false;
                            final long[] valueAL = subA.valueTable, valueBL = subB.valueTable;
                            final long tmpValue = valueAL[posA];
                            valueRelease(valueAL, posA, valueBL[posB]);
                            valueRelease(valueBL, posB, tmpValue);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean containsKey(@NotNull Object key) {
        final HashBehavior<K> behavior;
        final long hash;
        final SubMap<K> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = (behavior).hashing64(key))) == null || sub == INIT_SUB) return false;

        final int maskL = sub.posMask;
        final K[] keyL = sub.keyTable;
        K currKey;
        for (int pos = fetchHash(hash); (currKey = keyAcquire(keyL, pos &= maskL)) != ((K) NULL_SLOT); ++pos) {
            if (behavior.equals(key, currKey)) {
                return true;
            }
        }
        return false;
    }

    public boolean containsValue(long value) {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            final K[] keyL;
            final long[] valueL = sub.valueTable;
            final int limit = (keyL = sub.keyTable).length;
            for (int pos = limit - 1; pos > -1; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    final long findValue = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) != currKey) continue;
                    if (value == findValue) return true;
                }
            }
        }
        return false;
    }

    public void forEach(@NotNull ObjLongBiConsumer<? super K> action) {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final K[] keyL;
            final long[] valueL = sub.valueTable;
            final int limit = (keyL = sub.keyTable).length;
            for (int pos = limit - 1; pos > -1 && remainingL > 0; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final long findValue = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) != currKey) continue;
                    action.accept(currKey, findValue);
                }
            }
        }
    }

    public void replaceAll(@NotNull ObjLongBiOperator<? super K> function) {
        final HashBehavior<K> behavior = this.hashBehavior;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final K[] keyL;
            final long[] valueL = sub.valueTable;
            final int limit = (keyL = sub.keyTable).length;
            for (int pos = limit - 1; pos > -1 && remainingL > 0; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) == ((K) NULL_SLOT)) continue;
                --remainingL;
                final long hash = behavior.hashing64(currKey);
                while (true) {
                    final long findValue = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) != currKey) break;
                    if (this.in_replaceMatch(currKey, function.apply(currKey, findValue),
                            findValue, true, behavior, hash)) {
                        break;
                    }
                }
            }
        }
    }

    public void removeIf(@NotNull ObjLongBiPredicate<? super K> filter) {
        final HashBehavior<K> behavior = this.hashBehavior;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final K[] keyL;
            final long[] valueL = sub.valueTable;
            final int limit = (keyL = sub.keyTable).length;
            for (int pos = limit - 1; pos > -1 && remainingL > 0; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) == ((K) NULL_SLOT)) continue;

                --remainingL;
                final long hash = behavior.hashing64(currKey);
                while (true) {
                    final long findValue = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) != currKey) break;
                    if (filter.test(currKey, findValue) && this.in_replaceMatch(currKey, findValue,
                            0, false, behavior, hash)) {
                        break;
                    }
                }
            }
        }
    }

    public void putAll(@NotNull Map<? extends K, ? extends Long> m) {
        if (m == this || m.isEmpty()) return;
        m.forEach(this::put);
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
        return toIntLimit(this.capacity64());
    }

    public long capacity64() {
        long result = 0L;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) result += sub.capacity();
        }
        return result;
    }

    public int remaining() {
        return toIntLimit(this.remaining64());
    }

    public long remaining64() {
        long result = 0L;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) result += sub.remaining();
        }
        return result;
    }

    public float getLoadFactor() {
        return this.loadFactor;
    }

    @NotNull
    public HashBehavior<K> getBehavior() {
        return this.hashBehavior;
    }

    public int size() {
        return toIntLimit(this.size64());
    }

    public long size64() {
        long result = 0;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) result += sub.size();
        }
        return result;
    }

    public boolean isEmpty() {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB && !sub.isEmpty()) return false;
        }
        return true;
    }

    @NotNull
    public ObjSet<K> keySet() {
        return new KeySet();
    }

    @NotNull
    public LongCollection values() {
        return new ValueCollection();
    }

    @NotNull
    public EntrySetExt<ObjLongMap.Entry<K>> entrySetRaw() {
        return new MapEntrySet();
    }

    public SubMap<K>[] mapTable() {
        return this.mapTable;
    }

    public void clear() {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.clear();
        }
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K>[] mapL = this.mapTable;
        final int splitCapacity = Math.max(newCapacity / mapL.length, 2);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.clear(splitCapacity);
        }
    }

    public void clear64(long newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K>[] mapL = this.mapTable;
        final int splitCapacity = (int) Math.min(Math.max(newCapacity / mapL.length, 2), HashContainer.MAXIMUM_CAPACITY);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.clear(splitCapacity);
        }
    }

    public boolean isJumbo() {
        return true;
    }

    public int hashCode() {
        int result = 0;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;
            result += sub.hashCode();
        }
        return result;
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof Map<?, ?>) {
            final Map<?, ?> castMap = (Map<?, ?>) o;
            try {
                final HashBehavior<K> behavior = this.hashBehavior;
                for (Map.Entry<?, ?> entry : castMap.entrySet()) {
                    final K srcKey = (K) entry.getKey();
                    final Long srcValue = (Long) entry.getValue();

                    final long hash;
                    final SubMap<K> sub;
                    if ((sub = this.subOpaque(behavior, hash = behavior.hashing64(srcKey))) == null) return false;

                    final int currPos = sub.find(sub.keyTable, behavior, srcKey, fetchHash(hash));
                    if (currPos < 0) return false;

                    if (!Objects.equals(srcValue, sub.valueTable[currPos])) return false;
                }
                return true;
            } catch (ClassCastException | NullPointerException unused) {
                return false;
            }
        }
        return false;
    }

    public String toString() {
        final StringBuilder sb = new StringBuilder();
        sb.append('{');
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;
            sub.fetchString(sb);
        }
        sb.append('}');
        return sb.toString();
    }

    private void writeObject(java.io.ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();

        out.writeLong(this.size64());
        for (SubMap<K> sub : this.mapTable) {
            if (sub == null || sub == INIT_SUB || sub.isEmpty()) continue;
            final K[] keyL;
            final long[] valueL = sub.valueTable;
            final int limit = (keyL = sub.keyTable).length;
            for (int pos = 0; pos < limit; pos++) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    out.writeObject(currKey);
                    out.writeLong(valueL[pos]);
                }
            }
        }
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        final long size = in.readLong();
        if (size < 0) throw new StreamCorruptedException();
        InternalCollectionUtil.SerialCheck.ioCheckHashBehavior(this.hashBehavior);
        InternalCollectionUtil.SerialCheck.ioCheckHashLoadFactor(this.loadFactor, 0.2f, 0.95f);
        final int shards = this.posMask + 1;
        if (shards < 2 || shards > MAX_SHARDS || (shards & (shards - 1)) != 0) throw new StreamCorruptedException();
        if (this.subMapInitSize < 2 || this.subMapInitSize > HashContainer.MAXIMUM_CAPACITY) throw new StreamCorruptedException();
        this.mapTable = (SubMap<K>[]) new SubMap<?>[shards];

        final long avgCap = size / shards;
        if (avgCap > HashContainer.MAXIMUM_CAPACITY) throw new StreamCorruptedException();
        final int initSize = InternalCollectionUtil.getCapacityPOT((int) avgCap);
        final HashBehavior<K> behavior = this.hashBehavior;
        for (long i = 0; i < size; i++) {
            final K currKey = (K) in.readObject();
            final long currValue = in.readLong();

            final long hash;
            final int pos;
            final SubMap<K> sub = this.subInit(this.getSubMapIndex(hash = behavior.hashing64(currValue)), initSize);
            final K[] keyL;
            if ((pos = sub.find(keyL = sub.keyTable, behavior, currKey, fetchHash(hash))) < 0) {
                sub.insert(keyL, pos, currKey, currValue);
            } else {
                InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
            }
        }
        UNSAFE.fullFence();
    }

    protected long[] valueToArray(long[] a, int sizeL) {
        if (sizeL < 1) return a;

        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        int idx = 0;
        final int mapLimit = this.mapTable.length;
        scan:
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final K[] keyL;
            final long[] valueL = sub.valueTable;
            final int limit = (keyL = sub.keyTable).length;
            for (int pos = limit - 1; pos > -1 && remainingL > 0; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final long findValue = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) != currKey) continue;
                    a[idx++] = findValue;
                    if (idx == sizeL) break scan;
                }
            }
        }
        if (a.length > idx) a[idx] = 0;
        return a;
    }

    protected long[] valueToArray() {
        final int sizeL = this.size();
        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        return this.valueToArray(this.newValueTable(sizeL), sizeL);
    }

    protected long[] valueToArray(long[] a) {
        final int sizeL = this.size();
        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        return this.valueToArray(a.length < sizeL ? this.newValueTable(sizeL) : a, sizeL);
    }

    protected <T> T[] toObjArray(T[] a, int sizeL, ObjLongBiFunction<? super K, Object> function) {
        if (sizeL < 1) return a;

        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        int idx = 0;
        final int mapLimit = this.mapTable.length;
        scan:
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final K[] keyL;
            final long[] valueL = sub.valueTable;
            final int limit = (keyL = sub.keyTable).length;
            for (int pos = limit - 1; pos > -1 && remainingL > 0; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final long findValue = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) != currKey) continue;
                    a[idx++] = (T) function.apply(currKey, findValue);
                    if (idx == sizeL) break scan;
                }
            }
        }
        if (a.length > idx) a[idx] = null;
        return a;
    }

    protected Object[] toObjArray(ObjLongBiFunction<? super K, Object> function) {
        final int sizeL = this.size();
        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        return this.toObjArray(new Object[sizeL], sizeL, function);
    }

    protected <T> T[] toObjArray(T[] a, ObjLongBiFunction<? super K, Object> function) {
        final int sizeL = this.size();
        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        return this.toObjArray(a.length < sizeL ? InternalCollectionUtil.newEmptyArray(a, sizeL) : a, sizeL, function);
    }

    public static class SubMap<K> implements HashContainer<K> {
        protected final int mapIdx;
        protected int size = 0;
        protected final int threshold;
        protected final int posMask;
        protected final K[] keyTable;
        protected final long[] valueTable;
        protected final ObjLongLinearProbingShardConcurrentHashMap<K> parent;
        protected SubMap<K> nextMap = null;

        protected int sizeInc() {
            UNSAFE.storeFence();
            return ++this.size;
        }

        protected void sizeDec() {
            UNSAFE.storeFence();
            --this.size;
        }

        protected SubMap() {
            this.mapIdx = -1;
            this.threshold = 0;
            this.posMask = 0;
            this.keyTable = null;
            this.valueTable = null;
            this.parent = null;
        }

        protected SubMap(int mapIdx, int initCap, final ObjLongLinearProbingShardConcurrentHashMap<K> parent) {
            this.mapIdx = mapIdx;
            this.threshold = InternalCollectionUtil.getHashTableThreshold(initCap, parent.loadFactor,false);
            this.posMask = initCap - 1;
            this.keyTable = parent.newTable(initCap);
            this.valueTable = parent.newValueTable(initCap);
            this.parent = parent;
        }

        protected SubMap(final SubMap<K> oldMap, int newCap, final K[] newKeyTable, final long[] newValueTable) {
            this.mapIdx = oldMap.mapIdx;
            this.size = oldMap.size;
            this.threshold = InternalCollectionUtil.getHashTableThreshold(newCap, oldMap.parent.loadFactor,false);
            this.posMask = newCap - 1;
            this.keyTable = newKeyTable;
            this.valueTable = newValueTable;
            this.parent = oldMap.parent;
            oldMap.nextMap = this;
        }

        public void in_resize(int newCapacity) {
            final ObjLongLinearProbingShardConcurrentHashMap<K> parentL = this.parent;
            final int minSize = InternalCollectionUtil.getHashTableCapacity(this.size + 1,
                    parentL.loadFactor),
                    newTargetCap = InternalCollectionUtil.checkHashCapacity(InternalCollectionUtil.getCapacityPOT(newCapacity)),
                    newCap = Math.max(minSize, Math.max(newTargetCap, 2));
            final K[] oldKey;
            if (newCap == (oldKey = this.keyTable).length) return;

            final int newMask = newCap - 1;
            final K[] newKey = this.parent.newTable(newCap);
            final long[] newValue = this.parent.newValueTable(newCap);

            if (this.size > 0) {
                final int oldCap = oldKey.length;
                for (int i = 0; i < oldCap; i++) {
                    final K currKey;
                    if ((currKey = oldKey[i]) != ((K) NULL_SLOT)) {
                        int pos = fetchHash(parentL.hashBehavior.hashing64(currKey)) & newMask;
                        while (newKey[pos] != ((K) NULL_SLOT)) {
                            pos = (pos + 1) & newMask;
                        }
                        newKey[pos] = currKey;
                        newValue[pos] = this.valueTable[i];
                    }
                }
            }

            this.parent.subUpdate(new SubMap<>(this, newCap, newKey, newValue));
        }

        public void resize(int newCapacity) {
            if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
            synchronized (this) {
                this.in_resize(newCapacity);
            }
        }

        public void reserve(int newMaxSize) {
            if (newMaxSize < 1) throw new IllegalArgumentException("Not a valid size: '" + newMaxSize + '\'');
            this.resize(InternalCollectionUtil.getHashTableCapacity(newMaxSize, this.parent.loadFactor));
        }

        protected long removeAt(final K[] keyL, int currPos) {
            final long[] valueL;
            final long result = (valueL = this.valueTable)[currPos];
            valueRelease(valueL, currPos, this.parent.defVal);

            final int maskL = this.posMask;
            int lastHole = -1;
            K currKey;
            for (int holePos = currPos, nextPos = holePos, dist = 1; (currKey = keyL[nextPos = (nextPos + 1) & maskL]) != ((K) NULL_SLOT); dist++) {
                if (((nextPos - (fetchHash(this.parent.hashBehavior.hashing64(currKey)) & maskL)) & maskL) >= dist) {
                    keyRelease(keyL, holePos, currKey);
                    valueRelease(valueL, holePos, valueL[nextPos]);
                    holePos = lastHole = nextPos;
                    dist = 0;
                }
            }
            keyRelease(keyL, lastHole != -1 ? lastHole : currPos, ((K) NULL_SLOT));
            this.sizeDec();
            return result;
        }

        protected void checkExpand(final K[] keyL) {
            if (this.sizeInc() >= this.threshold) this.in_resize(InternalCollectionUtil.expandHashArray(keyL.length));
        }

        protected int find(final K[] keyL, final HashBehavior<K> behavior, Object key, int castHash) {
            int pos = castHash;
            for (K currKey; (currKey = keyL[pos &= this.posMask]) != ((K) NULL_SLOT); ++pos) {
                if (behavior.equals(key, currKey)) {
                    return pos;
                }
            }
            return ~pos;
        }

        protected long insert(final K[] keyL, int pos, final K key, final long value) {
            final int realPos;
            this.valueTable[realPos = ~pos] = value;
            keyRelease(keyL, realPos, key);
            this.checkExpand(keyL);
            return value;
        }

        protected long reversedGet(final K[] keyL, final long[] valueL, Object key, int pos, int limit, long defaultValue) {
            for (K currKey; (currKey = keyL[pos]) != ((K) NULL_SLOT) && pos != limit; pos = (pos - 1) & this.posMask) {
                if (currKey == key) {
                    final long result = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) == currKey) return result;
                }
            }
            return defaultValue;
        }

        protected boolean reversedMatch(final K[] keyL, final long[] valueL, Object key, Object value, int pos, int limit) {
            for (K currKey; (currKey = keyL[pos]) != ((K) NULL_SLOT) && pos != limit; pos = (pos - 1) & this.posMask) {
                if (currKey == key) {
                    final long result = valueAcquire(valueL, pos);
                    if (keyAcquire(keyL, pos) == currKey) return Objects.equals(value, result);
                }
            }
            return false;
        }

        public int capacity() {
            return this.keyTable.length;
        }

        public int remaining() {
            return this.threshold - this.size();
        }

        public float getLoadFactor() {
            return this.parent.getLoadFactor();
        }

        @NotNull
        public HashBehavior<K> getBehavior() {
            return this.parent.getBehavior();
        }

        public int size() {
            final int result = this.size;
            UNSAFE.loadFence();
            return result;
        }

        public boolean isEmpty() {
            return this.size() < 1;
        }

        public K[] keyTable() {
            return this.keyTable;
        }

        public long[] valueTable() {
            return this.valueTable;
        }

        protected void in_clear(int newCapacity, boolean resize) {
            synchronized (this) {
                if (resize && this.keyTable.length == newCapacity && this.isEmpty()) return;
                final K[] newKey = this.parent.newTable(newCapacity);
                final long[] newValue = this.parent.newValueTable(newCapacity);
                this.size = 0;
                this.parent.subUpdate(new SubMap<>(this, newCapacity, newKey, newValue));
            }
        }

        public void clear() {
            if (this.isEmpty()) return;
            this.in_clear(this.keyTable.length, false);
        }

        public void clear(int newCapacity) {
            if (newCapacity < 0) throw new IllegalArgumentException();
            this.in_clear(InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))), true);
        }

        public int hashCode() {
            if (this.isEmpty()) return 0;

            int result = 0;
            int remainingL = this.size();
            final K[] keyL;
            final int limit = (keyL = this.keyTable).length;
            for (int pos = limit - 1; pos > -1 && remainingL > 0; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final long findValue = valueAcquire(this.valueTable, pos);
                    if (keyAcquire(keyL, pos) != currKey) continue;
                    result += Objects.hashCode(currKey) ^ Long.hashCode(findValue);
                }
            }
            return result;
        }

        protected void fetchString(StringBuilder sb) {
            int remainingL = this.size();
            final K[] keyL;
            final int limit = (keyL = this.keyTable).length;
            for (int pos = limit - 1; pos > -1 && remainingL > 0; pos--) {
                final K currKey;
                if ((currKey = keyL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final long findValue = valueAcquire(this.valueTable, pos);
                    if (keyAcquire(keyL, pos) != currKey) continue;
                    if (sb.length() > 1) sb.append(',').append(' ');
                    sb.append(currKey != this.parent ? currKey : "(this Map)")
                            .append('=')
                            .append(findValue);
                }
            }
        }

        public String toString() {
            if (this.isEmpty()) return "{}";

            final StringBuilder sb = new StringBuilder();
            sb.append('{');
            this.fetchString(sb);
            sb.append('}');
            return sb.toString();
        }
    }

    protected class Node implements ObjLongMap.Entry<K> {
        protected K tmpKey;
        protected long tmpValue;

        protected Node update(K tmpKey, long tmpValue) {
            this.tmpKey = tmpKey;
            this.tmpValue = tmpValue;
            return this;
        }

        protected Node() {}

        protected Node(K tmpKey, long tmpValue) {
            this.tmpKey = tmpKey;
            this.tmpValue = tmpValue;
        }

        public K getKey() {
            return this.tmpKey;
        }

        public long getValueRaw() {
            return this.tmpValue;
        }

        public long setValue(long newValue) {
            final long result = this.tmpValue;
            this.tmpValue = newValue;
            ObjLongLinearProbingShardConcurrentHashMap.this.put(this.tmpKey, newValue);
            return result;
        }

        public String toString() {
            return this.tmpKey + "=" + this.tmpValue;
        }

        public int hashCode() {
            return Objects.hashCode(this.tmpKey) ^ Long.hashCode(this.tmpValue);
        }

        public boolean equals(Object obj) {
            if (obj == this) return true;

            if (!(obj instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> cast = (Map.Entry<?, ?>) obj;
            return Objects.equals(this.tmpKey, cast.getKey())
                    && Objects.equals(this.tmpValue, cast.getValue());
        }
    }

    protected abstract class CachedTable {
        protected int mapIdx = 0;
        protected int mapLimit;
        protected SubMap<K> sub = null;

        protected int scanNextMap(int start) {
            SubMap<K> findMap = null;
            final int limitL = this.mapLimit;
            int findMapIdx;
            for (findMapIdx = start; findMapIdx < limitL; findMapIdx++) {
                final SubMap<K> currMap;
                if ((currMap = ObjLongLinearProbingShardConcurrentHashMap.this.subOpaque(findMapIdx)) != null
                        && currMap != INIT_SUB && !currMap.isEmpty()) {
                    findMap = currMap;
                    break;
                }
            }

            this.sub = findMap;
            return this.mapIdx = findMapIdx;
        }
    }

    protected abstract class MapIterator<C> extends CachedTable {
        protected int remaining = 0;
        protected int pos = -1;
        protected K pickKey = ((K) NULL_SLOT);
        protected K nextKey = ((K) NULL_SLOT);
        protected long pickValue = 0;
        protected long nextValue = 0;

        protected MapIterator() {
            this.mapLimit = ObjLongLinearProbingShardConcurrentHashMap.this.mapTable.length;
            this.scanNextMap(0);
            this.scanNextPos(-1);
        }

        protected int getCurrRemaining() {
            final int result;
            return (result = this.remaining) < 0 ? this.remaining = this.sub.size() : result;
        }

        protected void scanNextPos(int start) {
            int findPos = start;
            K findKey = ((K) NULL_SLOT);

            final int limitL = this.mapLimit;
            scan:
            for (int currMapIdx = this.mapIdx; currMapIdx < limitL; currMapIdx = this.scanNextMap(currMapIdx + 1)) {
                final int remainingL = this.getCurrRemaining();
                final K[] keyL = this.sub.keyTable;
                final long[] valueL = this.sub.valueTable;
                for (findPos = findPos < 0 ? keyL.length - 1 : findPos; findPos > -1 && remainingL > 0; --findPos) {
                    K currKey;
                    if ((currKey = keyL[findPos]) != ((K) NULL_SLOT)) {
                        --this.remaining;
                        final long findValue = valueAcquire(valueL, findPos);
                        if (keyAcquire(keyL, findPos) != currKey) continue;
                        --findPos;
                        this.nextValue = findValue;
                        findKey = currKey;
                        break scan;
                    }
                }
                this.remaining = -1;
                findPos = -1;
            }
            this.pos = findPos;
            this.nextKey = findKey;
        }

        public boolean hasNext() {
            return this.nextKey != ((K) NULL_SLOT);
        }

        protected MapIterator<C> advance() {
            final K currKey;
            if ((currKey = this.nextKey) == ((K) NULL_SLOT)) throw new NoSuchElementException();

            this.pickKey = currKey;
            this.pickValue = this.nextValue;
            this.scanNextPos(this.pos);
            return this;
        }

        public void remove() {
            final K pickKeyL;
            if ((pickKeyL = this.pickKey) == ((K) NULL_SLOT)) throw new IllegalStateException();
            this.pickKey = ((K) NULL_SLOT);
            ObjLongLinearProbingShardConcurrentHashMap.this.remove(pickKeyL, this.pickValue);
        }

        protected abstract void consumerProxy(C action, K key, long value);

        public void forEachRemaining(@NotNull C action) {
            K lastKey;
            long lastValue = this.nextValue;
            if ((lastKey = this.nextKey) != ((K) NULL_SLOT)) {
                this.consumerProxy(action, lastKey, lastValue);
            } else {
                return;
            }

            int findPos = this.pos, remainingL = this.remaining;
            if (remainingL < 0) remainingL = Integer.MAX_VALUE;
            for (int currMapIdx = this.mapIdx; currMapIdx < this.mapLimit; currMapIdx = this.scanNextMap(currMapIdx + 1)) {
                if (remainingL == Integer.MAX_VALUE) remainingL = this.sub.size();
                final K[] keyL = this.sub.keyTable;
                final long[] valueL = this.sub.valueTable;
                for (findPos = findPos < 0 ? (keyL.length - 1) : findPos; findPos > -1 && remainingL > 0; --findPos) {
                    K currKey;
                    if ((currKey = keyL[findPos]) != ((K) NULL_SLOT)) {
                        --remainingL;
                        final long findValue = valueAcquire(valueL, findPos);
                        if (keyAcquire(keyL, findPos) != currKey) continue;
                        this.consumerProxy(action, lastKey = currKey, lastValue = findValue);
                    }
                }
                remainingL = Integer.MAX_VALUE;
                findPos = -1;
            }
            this.pickKey = lastKey;
            this.pickValue = lastValue;
            this.nextKey = ((K) NULL_SLOT);
        }
    }

    protected abstract class MapSpliterator<C, S> extends CachedTable {
        protected int index;
        protected int limitCap;
        protected long estSize;

        protected MapSpliterator() {
            this.mapIdx = -1;
            this.mapLimit = -1;
            this.index = 0;
            this.limitCap = -1;
            this.estSize = 0;
        }

        protected MapSpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<C, S> parent) {
            this.mapLimit = mapLimit;
            this.index = index;
            this.limitCap = limitCap;
            this.estSize = estSize;
            if (parent != null && parent.sub != null) {
                this.mapIdx = mapIdx;
                this.sub = parent.sub;
            } else {
                this.scanNextMap(mapIdx);
            }
        }

        protected int getMapIdx() {
            final int newIdx;
            if ((newIdx = this.mapIdx) > -1) return newIdx;
            return this.scanNextMap(0);
        }

        protected int getMapLimit() {
            final int newLimit;
            if ((newLimit = this.mapLimit) > -1) return newLimit;
            this.estSize = ObjLongLinearProbingShardConcurrentHashMap.this.size64();
            return this.mapLimit = ObjLongLinearProbingShardConcurrentHashMap.this.mapTable.length;
        }

        protected int getTableLimit(final K[] keyL) {
            final int newLimit;
            if ((newLimit = this.limitCap) > -1) return newLimit;
            return keyL != null ? keyL.length : 0;
        }

        protected abstract S splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<C, S> parent);

        public S trySplit() {
            final int currMapLimit = this.getMapLimit(), currMapIdx = this.getMapIdx(), midMapIdx = (currMapIdx + currMapLimit) >>> 1;
            if (currMapIdx >= currMapLimit) return null;
            if (currMapIdx < midMapIdx) {
                return this.splitProxy(this.mapLimit = midMapIdx, currMapLimit, 0, -1, this.estSize >>>= 1, null);
            } else {
                final SubMap<K> currSub;
                if ((currSub = this.sub) == null) return null;
                final int newTableLimit = this.getTableLimit(currSub.keyTable), newTableIdx = this.index, midTableIdx = (newTableIdx + newTableLimit) >>> 1;
                return newTableIdx < midTableIdx ? this.splitProxy(currMapIdx, currMapLimit, newTableIdx, this.index = midTableIdx, this.estSize >>>= 1, this) : null;
            }
        }

        protected abstract void consumerProxy(C action, K key, long value);

        public boolean tryAdvance(@NotNull C action) {
            final int mapLimit = this.getMapLimit();
            int idxL = this.index;
            for (int currMapIdx = this.getMapIdx(); currMapIdx < mapLimit; currMapIdx = this.scanNextMap(currMapIdx + 1)) {
                final K[] keyL;
                final long[] valueL = this.sub.valueTable;
                for (final int limit = this.getTableLimit(keyL = this.sub.keyTable); idxL < limit; ++idxL) {
                    K currKey;
                    if ((currKey = keyL[idxL]) != ((K) NULL_SLOT)) {
                        final long findValue = valueAcquire(valueL, idxL);
                        if (keyAcquire(keyL, idxL) != currKey) continue;
                        this.consumerProxy(action, currKey, findValue);
                        this.index = idxL + 1;
                        return true;
                    }
                }
                idxL = 0;
            }
            return false;
        }

        public void forEachRemaining(@NotNull C action) {
            final int mapLimit = this.getMapLimit();
            int idxL = this.index;
            for (int currMapIdx = this.getMapIdx(); currMapIdx < mapLimit; currMapIdx = this.scanNextMap(currMapIdx + 1)) {
                final K[] keyL;
                final long[] valueL = this.sub.valueTable;
                for (final int limit = this.getTableLimit(keyL = this.sub.keyTable); idxL < limit; ++idxL) {
                    K currKey;
                    if ((currKey = keyL[idxL]) != ((K) NULL_SLOT)) {
                        final long findValue = valueAcquire(valueL, idxL);
                        if (keyAcquire(keyL, idxL) != currKey) continue;
                        this.consumerProxy(action, currKey, findValue);
                    }
                }
                idxL = 0;
            }
        }

        public long estimateSize() {
            this.getMapLimit();
            return this.estSize;
        }

        public int characteristics() {
            return Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.CONCURRENT;
        }
    }

    protected class KeyIterator extends MapIterator<Consumer<? super K>> implements Iterator<K> {
        public K next() {
            return this.advance().pickKey;
        }

        protected void consumerProxy(Consumer<? super K> action, K key, long value) {
            action.accept(key);
        }
    }

    protected class ValueIterator extends MapIterator<LongConsumer> implements LongIterator {
        public long nextLong() {
            return this.advance().pickValue;
        }

        protected void consumerProxy(LongConsumer action, K key, long value) {
            action.accept(value);
        }
    }

    protected class MapEntryIterator extends MapIterator<Consumer<? super ObjLongMap.Entry<K>>> implements Iterator<ObjLongMap.Entry<K>> {
        public ObjLongMap.Entry<K> next() {
            this.advance();
            return new Node(this.pickKey, this.pickValue);
        }

        protected void consumerProxy(Consumer<? super Entry<K>> action, K key, long value) {
            action.accept(new Node(key, value));
        }
    }

    protected class MapEntryViewIterator extends MapIterator<Consumer<? super ObjLongMap.Entry<K>>> implements Iterator<ObjLongMap.Entry<K>> {
        protected final Node tmpEntry = new Node();

        public ObjLongMap.Entry<K> next() {
            this.advance();
            return this.tmpEntry.update(this.pickKey, this.pickValue);
        }

        protected void consumerProxy(Consumer<? super ObjLongMap.Entry<K>> action, K key, long value) {
            action.accept(this.tmpEntry.update(key, value));
        }
    }

    protected class KeySpliterator extends MapSpliterator<Consumer<? super K>, Spliterator<K>> implements Spliterator<K> {
        protected KeySpliterator() {
            super();
        }

        protected KeySpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super K>, Spliterator<K>> parent) {
            super(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected Spliterator<K> splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super K>, Spliterator<K>> parent) {
            return new KeySpliterator(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected void consumerProxy(Consumer<? super K> action, K key, long value) {
            action.accept(key);
        }
    }

    protected class ValueSpliterator extends MapSpliterator<LongConsumer, LongSpliterator> implements LongSpliterator {
        protected ValueSpliterator() {
            super();
        }

        protected ValueSpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<LongConsumer, LongSpliterator> parent) {
            super(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected LongSpliterator splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<LongConsumer, LongSpliterator> parent) {
            return new ValueSpliterator(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected void consumerProxy(LongConsumer action, K key, long value) {
            action.accept(value);
        }

        public int characteristics() {
            return Spliterator.NONNULL | Spliterator.CONCURRENT;
        }
    }

    protected class MapEntrySpliterator extends MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> implements Spliterator<ObjLongMap.Entry<K>> {
        protected MapEntrySpliterator() {
            super();
        }

        protected MapEntrySpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> parent) {
            super(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected Spliterator<ObjLongMap.Entry<K>> splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> parent) {
            return new MapEntrySpliterator(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected void consumerProxy(Consumer<? super ObjLongMap.Entry<K>> action, K key, long value) {
            action.accept(new Node(key, value));
        }
    }

    protected class MapEntryViewSpliterator extends MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> implements Spliterator<ObjLongMap.Entry<K>> {
        protected final Node tmpEntry = new Node();

        protected MapEntryViewSpliterator() {
            super();
        }

        protected MapEntryViewSpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> parent) {
            super(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected Spliterator<ObjLongMap.Entry<K>> splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjLongMap.Entry<K>>, Spliterator<ObjLongMap.Entry<K>>> parent) {
            return new MapEntryViewSpliterator(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected void consumerProxy(Consumer<? super ObjLongMap.Entry<K>> action, K key, long value) {
            action.accept(this.tmpEntry.update(key, value));
        }
    }

    protected class KeySet extends AbstractObjSet<K> implements JumboContainer {
        public void resize(int newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.resize(newCapacity);
        }

        public void resize64(long newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.resize64(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjLongLinearProbingShardConcurrentHashMap.this.reserve(newMaxSize);
        }

        public void reserve64(long newMaxSize) {
            ObjLongLinearProbingShardConcurrentHashMap.this.reserve64(newMaxSize);
        }

        public void shrink() {
            ObjLongLinearProbingShardConcurrentHashMap.this.shrink();
        }

        public boolean contains(@NotNull Object o) {
            return ObjLongLinearProbingShardConcurrentHashMap.this.containsKey(o);
        }

        public boolean removeElement(@NotNull Object o) {
            checkKey(o);

            final HashBehavior<K> behavior;
            final long hash;
            SubMap<K> sub;
            if ((sub = ObjLongLinearProbingShardConcurrentHashMap.this.subOpaque(
                    behavior = ObjLongLinearProbingShardConcurrentHashMap.this.hashBehavior,
                    hash = behavior.hashing64(o))) == null || sub == INIT_SUB) return false;
            final int castHash = fetchHash(hash);

            while (true) {
                final int maskL = sub.posMask;
                final K[] keyL = sub.keyTable;

                K findKey = ((K) NULL_SLOT);
                int findPos = castHash;
                for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                    if (behavior.equals(o, currKey)) {
                        if (keyAcquire(keyL, findPos) == currKey
                                || keyAcquire(keyL, findPos = (findPos - 1) & maskL) == currKey) {
                            findKey = currKey;
                        } else findPos = ~findPos;
                        break;
                    }
                }

                if (findPos < 0 || findKey != ((K) NULL_SLOT)) {
                    synchronized (sub) {
                        if (sub.nextMap != null) {
                            sub = sub.nextMap;
                            continue;
                        }

                        int realFindPos = findPos < 0 ? ~findPos : findPos;
                        if (findKey != ((K) NULL_SLOT) && (
                                findKey == keyL[realFindPos] || o == keyL[realFindPos]
                                        || findKey == keyL[realFindPos = (realFindPos - 1) & maskL] || o == keyL[realFindPos])) {
                            sub.removeAt(keyL, realFindPos);
                            return true;
                        }

                        findPos = castHash;
                        for (K currKey; (currKey = keyL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                            if (behavior.equals(o, currKey)) {
                                sub.removeAt(keyL, realFindPos);
                                return true;
                            }
                        }
                    }
                }
                return false;
            }
        }

        public void forEach(@NotNull Consumer<? super K> action) {
            ObjLongLinearProbingShardConcurrentHashMap.this.forEach((K l_t, long l_u) -> action.accept(l_t));
        }

        public int capacity() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.capacity();
        }

        public long capacity64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.capacity64();
        }

        public int remaining() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.remaining();
        }

        public long remaining64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.remaining64();
        }

        public int size() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.size();
        }

        public long size64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.size64();
        }

        @NotNull
        public Iterator<K> iterator() {
            return new KeyIterator();
        }

        @NotNull
        public Spliterator<K> spliterator() {
            return new KeySpliterator();
        }

        public void clear() {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear(newCapacity);
        }

        public void clear64(long newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear64(newCapacity);
        }

        public boolean isJumbo() {
            return true;
        }

        @NotNull
        public Object[] toArray() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.toObjArray((l_t, l_v) -> l_t);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjLongLinearProbingShardConcurrentHashMap.this.toObjArray(a, (l_t, l_v) -> l_t);
        }
    }

    protected class ValueCollection extends AbstractLongCollection implements JumboContainer {
        public void resize(int newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.resize(newCapacity);
        }

        public void resize64(long newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.resize64(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjLongLinearProbingShardConcurrentHashMap.this.reserve(newMaxSize);
        }

        public void reserve64(long newMaxSize) {
            ObjLongLinearProbingShardConcurrentHashMap.this.reserve64(newMaxSize);
        }

        public void shrink() {
            ObjLongLinearProbingShardConcurrentHashMap.this.shrink();
        }

        public boolean contains(long o) {
            return ObjLongLinearProbingShardConcurrentHashMap.this.containsValue(o);
        }

        public void forEach(@NotNull LongConsumer action) {
            ObjLongLinearProbingShardConcurrentHashMap.this.forEach((K l_t, long l_u) -> action.accept(l_u));
        }

        public int capacity() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.capacity();
        }

        public long capacity64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.capacity64();
        }

        public int remaining() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.remaining();
        }

        public long remaining64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.remaining64();
        }

        public int size() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.size();
        }

        public long size64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.size64();
        }

        @NotNull
        public LongIterator iterator() {
            return new ValueIterator();
        }

        @NotNull
        public LongSpliterator spliterator() {
            return new ValueSpliterator();
        }

        public void clear() {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear(newCapacity);
        }

        public void clear64(long newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear64(newCapacity);
        }

        public boolean isJumbo() {
            return true;
        }

        public long[] toArrayRaw() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.valueToArray();
        }

        public long[] toArray(long[] a) {
            return ObjLongLinearProbingShardConcurrentHashMap.this.valueToArray(a);
        }

        @NotNull
        public Object[] toArray() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.toObjArray((l_t, l_v) -> l_v);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjLongLinearProbingShardConcurrentHashMap.this.toObjArray(a, (l_t, l_v) -> l_v);
        }
    }

    protected class MapEntrySet extends AbstractObjSet<ObjLongMap.Entry<K>> implements EntrySetExt<ObjLongMap.Entry<K>>, JumboContainer {
        protected final Node tmpEntry = new Node();

        public void resize(int newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.resize(newCapacity);
        }

        public void resize64(long newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.resize64(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjLongLinearProbingShardConcurrentHashMap.this.reserve(newMaxSize);
        }

        public void reserve64(long newMaxSize) {
            ObjLongLinearProbingShardConcurrentHashMap.this.reserve64(newMaxSize);
        }

        public void shrink() {
            ObjLongLinearProbingShardConcurrentHashMap.this.shrink();
        }

        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            final Object key = entryCast.getKey();
            if (key == null) return false;
            final Object value = entryCast.getValue();
            if (!(value instanceof Long)) return false;

            final HashBehavior<K> behavior;
            final long hash;
            final SubMap<K> sub;
            if ((sub = ObjLongLinearProbingShardConcurrentHashMap.this.subOpaque(
                    behavior = ObjLongLinearProbingShardConcurrentHashMap.this.hashBehavior,
                    hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return false;

            final int maskL = sub.posMask, castHash;
            final K[] keyL = sub.keyTable;
            K currKey;
            for (int pos = castHash = fetchHash(hash); (currKey = keyL[pos &= maskL]) != ((K) NULL_SLOT); ++pos) {
                if (behavior.equals(key, currKey)) {
                    final long[] valueL = sub.valueTable;
                    final long resultOri = valueAcquire(valueL, pos);
                    final K oriKey;
                    if ((oriKey = keyAcquire(keyL, pos)) == currKey) return Objects.equals(value, resultOri);

                    final long resultMov = valueAcquire(valueL, pos = (pos - 1) & maskL);
                    final K movKey;
                    if ((movKey = keyAcquire(keyL, pos)) == currKey) return Objects.equals(value, resultMov);
                    if (oriKey == ((K) NULL_SLOT) || movKey == ((K) NULL_SLOT)) return false;

                    final int limit;
                    return (pos = (pos - 1) & maskL) != (limit = ((castHash & maskL) - 1) & maskL)
                            && sub.reversedMatch(keyL, valueL, currKey, value, pos, limit);
                }
            }
            return false;
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            return ObjLongLinearProbingShardConcurrentHashMap.this.remove(entryCast.getKey(), entryCast.getValue());
        }

        public void forEach(@NotNull Consumer<? super ObjLongMap.Entry<K>> action) {
            ObjLongLinearProbingShardConcurrentHashMap.this.forEach((K l_t, long l_u) -> action.accept(new Node(l_t, l_u)));
        }

        public void viewForEach(@NotNull Consumer<? super ObjLongMap.Entry<K>> action) {
            ObjLongLinearProbingShardConcurrentHashMap.this.forEach((K l_t, long l_u) -> action.accept(this.tmpEntry.update(l_t, l_u)));
        }

        public int capacity() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.capacity();
        }

        public long capacity64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.capacity64();
        }

        public int remaining() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.remaining();
        }

        public long remaining64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.remaining64();
        }

        public int size() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.size();
        }

        public long size64() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.size64();
        }

        @NotNull
        public Iterator<ObjLongMap.Entry<K>> iterator() {
            return new MapEntryIterator();
        }

        @NotNull
        public Iterator<ObjLongMap.Entry<K>> viewIterator() {
            return new MapEntryViewIterator();
        }

        @NotNull
        public Spliterator<ObjLongMap.Entry<K>> spliterator() {
            return new MapEntrySpliterator();
        }

        @NotNull
        public Spliterator<ObjLongMap.Entry<K>> viewSpliterator() {
            return new MapEntryViewSpliterator();
        }

        public void clear() {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear(newCapacity);
        }

        public void clear64(long newCapacity) {
            ObjLongLinearProbingShardConcurrentHashMap.this.clear64(newCapacity);
        }

        public boolean isJumbo() {
            return true;
        }

        @NotNull
        public Object[] toArray() {
            return ObjLongLinearProbingShardConcurrentHashMap.this.toObjArray(Node::new);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjLongLinearProbingShardConcurrentHashMap.this.toObjArray(a, Node::new);
        }
    }
}
