package io.github.shiozakanaptr.acext.util.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.*;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongIterator;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSpliterator;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjObjConcurrentMap;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjObjMap;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjSet;
import io.github.shiozakanaptr.acext.util.HashBehaviorFactory;
import io.github.shiozakanaptr.acext.util.InternalCollectionUtil;
import io.github.shiozakanaptr.acext.util.collection.longtype.AbstractLongCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.LongLongBiFunction;
import io.github.shiozakanaptr.acext.util.function.longtype.LongUnaryOperator;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiConsumer;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiFunction;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiOperator;
import io.github.shiozakanaptr.acext.util.function.objecttype.ObjLongBiPredicate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sun.misc.Unsafe;

import java.io.IOException;
import java.io.Serializable;
import java.io.StreamCorruptedException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.*;
import java.util.function.*;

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
 * Note this implementation will not apply any additional hash mix to the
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
public class ObjObjLinearProbingShardConcurrentHashMap<K, V> implements ObjObjConcurrentMap<K, V>, HashContainer<K>, JumboContainer, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static int MAX_SHARDS = 1 << 30;
    protected final static Object NULL_SLOT = null;
    protected final static SubMap<Object, Object> INIT_SUB = new SubMap<>();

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

            SUBMAP_OFFSET = UNSAFE.arrayBaseOffset(ObjObjLinearProbingShardConcurrentHashMap.SubMap[].class);
            final int subMapScale = UNSAFE.arrayIndexScale(ObjObjLinearProbingShardConcurrentHashMap.SubMap[].class);
            if ((subMapScale & (subMapScale - 1)) != 0) {
                throw new ExceptionInInitializerError("Sizeof error.");
            }
            SUBMAP_SHIFT = 31 - Integer.numberOfLeadingZeros(subMapScale);

            SUB_MAP_FIELD = UNSAFE.objectFieldOffset(ObjObjLinearProbingShardConcurrentHashMap.class.getDeclaredField("mapTable"));
        } catch (Throwable e) {
            throw new ExceptionInInitializerError("Unsafe init failed: " + e.getMessage());
        }
    }

    protected final int posMask;
    protected final int subMapInitSize;
    protected final float loadFactor;
    protected V defVal = null;
    protected final HashBehavior<K> hashBehavior;
    protected transient SubMap<K, V>[] mapTable;

    protected static void checkKey(Object key) {
        if (key == null) throw new NullPointerException();
    }

    /**
     * @param shards the total sub-map numbers, will auto conversion to {@code 2^n} that greater than or equal to the value.
     * @param shardInitialCapacity the initial size for each sub-map, will auto conversion to {@code 2^n} that greater than or equal to the value.
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjLinearProbingShardConcurrentHashMap(int shards, int shardInitialCapacity, float loadFactor, @NotNull final HashBehavior<K> hashBehavior) {
        if (shards < 2 || shards > MAX_SHARDS) throw new IllegalArgumentException("Illegal map shards '" + shards + "' over '" + MAX_SHARDS + '\'');
        final int shardsNum = InternalCollectionUtil.getCapacityPOT(shards);
        this.posMask = shardsNum - 1;
        this.subMapInitSize = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(shardInitialCapacity, 2)));
        this.loadFactor = InternalCollectionUtil.checkHashLoadFactor(loadFactor, 0.2f, 0.95f);
        this.hashBehavior = hashBehavior;
        this.mapTable = (SubMap<K, V>[]) new SubMap<?, ?>[shardsNum];
        UNSAFE.fullFence();
    }

    /**
     * @param shardInitialCapacity the initial size for each sub-map, will auto conversion to {@code 2^n} that greater than or equal to the value.
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     */
    public ObjObjLinearProbingShardConcurrentHashMap(int shardInitialCapacity, float loadFactor) {
        this(DEFAULT_SHARDS, shardInitialCapacity, loadFactor, HashBehaviorFactory.fibonacci());
    }

    public ObjObjLinearProbingShardConcurrentHashMap() {
        this(HashContainer.DEFAULT_INITIAL_CAPACITY, HashContainer.DEFAULT_LOAD_FACTOR);
    }

    /**
     * @param loadFactor typical <b>[0.7f, 0.8f]</b>, range <b>[0.2f, 0.95f]</b>.
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjLinearProbingShardConcurrentHashMap(@NotNull final Map<? extends K, ? extends V> source, float loadFactor, @NotNull final HashBehavior<K> hashBehavior) {
        this(DEFAULT_SHARDS, source.size() / DEFAULT_SHARDS, loadFactor, hashBehavior);
        this.putAll(source);
    }

    /**
     * @param hashBehavior should create a new ones from {@link HashBehaviorFactory}.
     */
    public ObjObjLinearProbingShardConcurrentHashMap(@NotNull final Map<? extends K, ? extends V> source, final HashBehavior<K> hashBehavior) {
        this(source, HashContainer.DEFAULT_LOAD_FACTOR, hashBehavior);
    }

    public ObjObjLinearProbingShardConcurrentHashMap(@NotNull final Map<? extends K, ? extends V> source) {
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

    protected SubMap<K, V> subOpaque(int mapIdx) {
        final SubMap<K, V> result = this.mapTable[mapIdx];
        UNSAFE.loadFence();
        return result;
    }

    protected SubMap<K, V> subOpaque(final HashBehavior<K> behavior, long hash) {
        return this.subOpaque(this.subMapIndex(behavior, hash));
    }

    protected SubMap<K, V> subInit(int mapIdx, int initCap) {
        SubMap<K, V> result;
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

    protected SubMap<K, V> subInit(int mapIdx) {
        return this.subInit(mapIdx, this.subMapInitSize);
    }

    protected SubMap<K, V> subInit(final HashBehavior<K> behavior, long hash) {
        return this.subInit(this.subMapIndex(behavior, hash), this.subMapInitSize);
    }

    protected void subUpdate(final SubMap<K, V> newSubMap) {
        UNSAFE.storeFence();
        this.mapTable[newSubMap.mapIdx] = newSubMap;
    }

    protected static Object keyAcquire(final Object[] tableL, int index) {
        final Object result = tableL[index];
        UNSAFE.loadFence();
        return result;
    }

    protected static void keyRelease(final Object[] tableL, int index, Object key) {
        UNSAFE.storeFence();
        tableL[index] = key;
    }

    protected static Object valueAcquire(final Object[] tableL, int index) {
        final Object result = tableL[index + 1];
        UNSAFE.loadFence();
        return result;
    }

    protected static <V> V valueRelease(final Object[] tableL, int index, V value) {
        UNSAFE.storeFence();
        tableL[index + 1] = value;
        return value;
    }

    protected static int fetchHash(long hash) {
        return Long.hashCode(hash) << 1;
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
    public V putLockFree(int subMapIndex, long keyHash, @NotNull K key, V value) {
        checkKey(key);

        final SubMap<K, V> sub = this.subInit(subMapIndex);
        final int maskL = sub.posMask;
        final Object[] tableL = sub.table;

        int pos = fetchHash(keyHash);
        for (Object currKey; (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (this.hashBehavior.equals(key, (K) currKey)) {
                final int valuePos;
                final Object result = tableL[valuePos = pos + 1];
                valueRelease(tableL, valuePos, value);
                return (V) result;
            }
        }
        tableL[pos + 1] = value;
        keyRelease(tableL, pos, key);
        sub.checkExpand(tableL);
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#putIfAbsent(Object, Object)
     */
    public V putIfAbsentLockFree(int subMapIndex, long keyHash, @NotNull K key, V value) {
        checkKey(key);

        final SubMap<K, V> sub = this.subInit(subMapIndex);
        final Object[] tableL;

        final int pos;
        if ((pos = sub.find(tableL = sub.table, this.hashBehavior, key, fetchHash(keyHash))) < 0) {
            sub.insert(tableL, pos, key, value);
            return this.defVal;
        }

        final int valuePos;
        final Object result;
        if ((result = tableL[valuePos = pos + 1]) != null) return (V) result;
        valueRelease(tableL, valuePos, value);
        return null;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#remove(Object)
     */
    public V removeLockFree(int subMapIndex, long keyHash, @NotNull Object key) {
        checkKey(key);

        final SubMap<K, V> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            Object currKey;
            for (int pos = fetchHash(keyHash); (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
                if (this.hashBehavior.equals(key, (K) currKey)) {
                    return sub.removeAt(tableL, pos);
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
    public boolean removeLockFree(int subMapIndex, long keyHash, @NotNull Object key, Object value) {
        checkKey(key);

        final SubMap<K, V> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final Object[] tableL;
            final int pos;
            if ((pos = sub.find(tableL = sub.table, this.hashBehavior, key, fetchHash(keyHash))) > -1 && Objects.equals(value, tableL[pos + 1])) {
                sub.removeAt(tableL, pos);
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
    public V replaceLockFree(int subMapIndex, long keyHash, @NotNull K key, V value) {
        checkKey(key);

        final SubMap<K, V> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            Object currKey;
            for (int pos = fetchHash(keyHash); (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
                if (this.hashBehavior.equals(key, (K) currKey)) {
                    final int valuePos;
                    final Object result = tableL[valuePos = pos + 1];
                    valueRelease(tableL, valuePos, value);
                    return (V) result;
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
    public boolean replaceLockFree(int subMapIndex, long keyHash, @NotNull K key, V oldValue, V newValue) {
        checkKey(key);

        final SubMap<K, V> sub;
        if ((sub = this.subOpaque(subMapIndex)) != null) {
            final Object[] tableL;
            final int pos;
            if ((pos = sub.find(tableL = sub.table, this.hashBehavior, key, fetchHash(keyHash))) > -1 && Objects.equals(oldValue, tableL[pos + 1])) {
                valueRelease(tableL, pos, newValue);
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
    public V computeIfAbsentLockFree(int subMapIndex, long keyHash, K key, @NotNull Function<? super K, ? extends V> mappingFunction) {
        checkKey(key);

        final SubMap<K, V> sub = this.subInit(subMapIndex);
        final int pos;
        final Object[] tableL;
        final Object currValue;
        if ((pos = sub.find(tableL = sub.table, this.hashBehavior, key, fetchHash(keyHash))) > -1 && (currValue = tableL[pos + 1]) != null) return (V) currValue;

        final V newValue = mappingFunction.apply(key);
        if (newValue != null) {
            return pos < 0 ? sub.insert(tableL, pos, key, newValue) : valueRelease(tableL, pos + 1, newValue);
        }
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#computeIfPresent(Object, BiFunction)
     */
    public V computeIfPresentLockFree(int subMapIndex, long keyHash, K key, @NotNull BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        checkKey(key);

        final SubMap<K, V> sub = this.subInit(subMapIndex);
        final int pos;
        final Object[] tableL;
        if ((pos = sub.find(tableL = sub.table, this.hashBehavior, key, fetchHash(keyHash))) < 0 || tableL[pos + 1] == null) return this.defVal;

        final int valuePos;
        final V newValue = remappingFunction.apply(key, (V) tableL[valuePos = pos + 1]);
        if (newValue != null) {
            return valueRelease(tableL, valuePos, newValue);
        }
        sub.removeAt(tableL, pos);
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see Map#compute(Object, BiFunction)
     */
    public V computeLockFree(int subMapIndex, long keyHash, K key, @NotNull BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        checkKey(key);

        final SubMap<K, V> sub = this.subInit(subMapIndex);
        final int pos;
        final Object[] tableL = sub.table;
        final V newValue = remappingFunction.apply(key, (pos = sub.find(tableL, this.hashBehavior, key, fetchHash(keyHash))) < 0 ? null : (V) tableL[pos + 1]);
        if (newValue != null) {
            return pos < 0 ? sub.insert(tableL, pos, key, newValue) : valueRelease(tableL, pos + 1, newValue);
        }

        if (pos > -1) {
            sub.removeAt(tableL, pos);
        }
        return this.defVal;
    }

    /**
     * @param subMapIndex the index of target sub-map, calculate by {@link #getSubMapIndex(long)}
     * @param keyHash the hash value of key, calculate by {@link #getKeyHash(Object)}
     *
     * @see MapExt#update(Object, Function)
     */
    public V updateLockFree(int subMapIndex, long keyHash, K key, @NotNull Function<? super V, ? extends V> updateFunction) {
        checkKey(key);

        final SubMap<K, V> sub = this.subInit(subMapIndex);
        final int pos;
        final Object[] tableL;
        final V newValue = updateFunction.apply((pos = sub.find(tableL = sub.table, this.hashBehavior, key, fetchHash(keyHash))) < 0
                ? this.defVal : (V) tableL[pos + 1]);
        return pos < 0 ? sub.insert(tableL, pos, key, newValue) : valueRelease(tableL, pos + 1, newValue);
    }

    // ====================================
    // ============== impl ================
    // ====================================

    public void resize(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K, V>[] mapL = this.mapTable;
        final int splitCapacity = Math.max(newCapacity / mapL.length, 2);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.resize(splitCapacity);
        }
    }

    public void resize64(long newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K, V>[] mapL = this.mapTable;
        final int splitCapacity = (int) Math.min(Math.max(newCapacity / mapL.length, 2), HashContainer.MAXIMUM_HALF_CAPACITY);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.resize(splitCapacity);
        }
    }

    public void reserve(int newMaxSize) {
        if (newMaxSize < 0) throw new IllegalArgumentException();
        final SubMap<K, V>[] mapL = this.mapTable;
        final int splitSize = Math.max(newMaxSize / mapL.length, 2);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.reserve(splitSize);
        }
    }

    public void reserve64(long newMaxSize) {
        if (newMaxSize < 0) throw new IllegalArgumentException();
        final SubMap<K, V>[] mapL = this.mapTable;
        final int splitSize = (int) Math.min(Math.max(newMaxSize / mapL.length, 2), HashContainer.MAXIMUM_HALF_CAPACITY);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.reserve(splitSize);
        }
    }

    public void shrink() {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;
            sub.shrink();
        }
    }

    public V get(@NotNull Object key) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        final SubMap<K, V> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return this.defVal;

        final int maskL = sub.posMask, castHash;
        final Object[] tableL = sub.table;
        Object currKey;
        for (int pos = castHash = fetchHash(hash); (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) {
                final Object resultOri = valueAcquire(tableL, pos + 1);
                final Object oriKey;
                if ((oriKey = keyAcquire(tableL, pos)) == currKey) return (V) resultOri;

                final Object resultMov = valueAcquire(tableL, (pos = (pos - 2) & maskL) + 1);
                final Object movKey;
                if ((movKey = keyAcquire(tableL, pos)) == currKey) return (V) resultMov;
                final V defValL = this.defVal;
                if (oriKey == ((K) NULL_SLOT) || movKey == ((K) NULL_SLOT)) return defValL;

                final int limit;
                return (pos = (pos - 2) & maskL) != (limit = ((castHash & maskL) - 2) & maskL) ?
                        sub.reversedGet(tableL, currKey, pos, limit, defValL) : defValL;
            }
        }
        return this.defVal;
    }

    public V getOrDefault(@NotNull Object key, V defaultValue) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        final SubMap<K, V> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return defaultValue;

        final int maskL = sub.posMask, castHash;
        final Object[] tableL = sub.table;
        Object currKey;
        for (int pos = castHash = fetchHash(hash); (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) {
                final Object resultOri = valueAcquire(tableL, pos + 1);
                final Object oriKey;
                if ((oriKey = keyAcquire(tableL, pos)) == currKey) return (V) resultOri;

                final Object resultMov = valueAcquire(tableL, (pos = (pos - 2) & maskL) + 1);
                final Object movKey;
                if ((movKey = keyAcquire(tableL, pos)) == currKey) return (V) resultMov;
                if (oriKey == ((K) NULL_SLOT) || movKey == ((K) NULL_SLOT)) return defaultValue;

                final int limit;
                return (pos = (pos - 2) & maskL) != (limit = ((castHash & maskL) - 2) & maskL) ?
                        sub.reversedGet(tableL, currKey, pos, limit, defaultValue) : defaultValue;
            }
        }
        return defaultValue;
    }

    public V put(@NotNull K key, @Nullable V value) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K, V> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    if (keyAcquire(tableL, findPos) == currKey
                            || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                        findKey = (K) currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                if (findKey != ((K) NULL_SLOT) && (
                        findKey == tableL[findPos] || key == tableL[findPos]
                                || findKey == tableL[findPos = (findPos - 2) & maskL] || key == tableL[findPos])) {
                    final int valuePos;
                    final Object result = tableL[valuePos = findPos + 1];
                    valueRelease(tableL, valuePos, value);
                    return (V) result;
                }

                findPos = castHash;
                for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                    if (behavior.equals(key, (K) currKey)) {
                        final int valuePos;
                        final Object result = tableL[valuePos = findPos + 1];
                        valueRelease(tableL, valuePos, value);
                        return (V) result;
                    }
                }
                tableL[findPos + 1] = value;
                keyRelease(tableL, findPos, key);
                sub.checkExpand(tableL);
            }
            return this.defVal;
        }
    }

    public V putIfAbsent(@NotNull K key, @Nullable V value) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K, V> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    final Object resultOri = valueAcquire(tableL, findPos + 1);
                    if (keyAcquire(tableL, findPos) == currKey) {
                        if (resultOri != null) {
                            return (V) resultOri;
                        } else {
                            findKey = (K) currKey;
                            break;
                        }
                    }

                    final Object resultMov = valueAcquire(tableL, (findPos = (findPos - 2) & maskL) + 1);
                    if (keyAcquire(tableL, findPos) == currKey) {
                        if (resultMov != null) {
                            return (V) resultMov;
                        } else {
                            findKey = (K) currKey;
                        }
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                if (findKey != ((K) NULL_SLOT) && (
                        findKey == tableL[findPos] || key == tableL[findPos]
                                || findKey == tableL[findPos = (findPos - 2) & maskL] || key == tableL[findPos])) {
                    final int valuePos;
                    final Object currValue = tableL[valuePos = findPos + 1];
                    if (currValue != null) {
                        return (V) currValue;
                    } else {
                        valueRelease(tableL, valuePos, value);
                        return null;
                    }
                }

                findPos = castHash;
                for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                    if (behavior.equals(key, (K) currKey)) {
                        final int valuePos;
                        final Object currValue = tableL[valuePos = findPos + 1];
                        if (currValue != null) {
                            return (V) currValue;
                        } else {
                            valueRelease(tableL, valuePos, value);
                            return null;
                        }
                    }
                }
                tableL[findPos + 1] = value;
                keyRelease(tableL, findPos, key);
                sub.checkExpand(tableL);
            }
            return this.defVal;
        }
    }

    protected V in_replace(Object key, Object value, boolean replaceMode, HashBehavior<K> behavior, long hash) {
        SubMap<K, V> sub;
        if ((sub = this.subOpaque(behavior, hash)) == null || sub == INIT_SUB) return this.defVal;
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    if (keyAcquire(tableL, findPos) == currKey
                            || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                        findKey = (K) currKey;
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
                            findKey == tableL[realFindPos] || key == tableL[realFindPos]
                                    || findKey == tableL[realFindPos = (realFindPos - 2) & maskL] || key == tableL[realFindPos])) {
                        if (replaceMode) {
                            final int valuePos;
                            final Object result = tableL[valuePos = realFindPos + 1];
                            valueRelease(tableL, valuePos, value);
                            return (V) result;
                        } else {
                            return sub.removeAt(tableL, realFindPos);
                        }
                    }

                    findPos = castHash;
                    for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                        if (behavior.equals(key, (K) currKey)) {
                            if (replaceMode) {
                                final int valuePos;
                                final Object result = tableL[valuePos = findPos + 1];
                                valueRelease(tableL, valuePos, value);
                                return (V) result;
                            } else {
                                return sub.removeAt(tableL, findPos);
                            }
                        }
                    }
                }
            }
            return this.defVal;
        }
    }

    protected boolean in_replaceMatch(Object key, Object oldValue, V newValue, boolean replaceMode, HashBehavior<K> behavior, long hash) {
        SubMap<K, V> sub;
        if ((sub = this.subOpaque(behavior, hash)) == null || sub == INIT_SUB) return false;
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    if (keyAcquire(tableL, findPos) == currKey
                            || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                        findKey = (K) currKey;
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
                            findKey == tableL[realFindPos] || key == tableL[realFindPos]
                                    || findKey == tableL[realFindPos = (realFindPos - 2) & maskL] || key == tableL[realFindPos])) {
                        final int valuePos;
                        if (Objects.equals(oldValue, tableL[valuePos = realFindPos + 1])) {
                            if (replaceMode) {
                                valueRelease(tableL, valuePos, newValue);
                            } else {
                                sub.removeAt(tableL, realFindPos);
                            }
                            return true;
                        }
                        return false;
                    }

                    findPos = castHash;
                    for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                        if (behavior.equals(key, (K) currKey)) {
                            final int valuePos;
                            if (Objects.equals(oldValue, tableL[valuePos = findPos + 1])) {
                                if (replaceMode) {
                                    valueRelease(tableL, valuePos, newValue);
                                } else {
                                    sub.removeAt(tableL, findPos);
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

    public V remove(@NotNull Object key) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replace(key, 0, false, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public boolean remove(@NotNull Object key, @Nullable Object value) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replaceMatch(key, value, null, false, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public V replace(@NotNull K key, @Nullable V value) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replace(key, value, true, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public boolean replace(@NotNull K key, @Nullable V oldValue, @Nullable V newValue) {
        checkKey(key);
        final HashBehavior<K> behavior;
        return this.in_replaceMatch(key, oldValue, newValue, true, behavior = this.hashBehavior, behavior.hashing64(key));
    }

    public V computeIfAbsent(@NotNull K key, @NotNull Function<? super K, ? extends V> mappingFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K, V> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    final Object resultOri = valueAcquire(tableL, findPos + 1);
                    if (keyAcquire(tableL, findPos) == currKey) {
                        if (resultOri != null) {
                            return (V) resultOri;
                        } else {
                            findKey = (K) currKey;
                            break;
                        }
                    }

                    final Object resultMov = valueAcquire(tableL, (findPos = (findPos - 2) & maskL) + 1);
                    if (keyAcquire(tableL, findPos) == currKey) {
                        if (resultMov != null) {
                            return (V) resultMov;
                        } else {
                            findKey = (K) currKey;
                        }
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                if (findKey != ((K) NULL_SLOT) && (
                        findKey == tableL[findPos] || key == tableL[findPos]
                                || findKey == tableL[findPos = (findPos - 2) & maskL] || key == tableL[findPos])) {
                    final int valuePos;
                    final Object currValue = tableL[valuePos = findPos + 1];
                    if (currValue != null) {
                        return (V) currValue;
                    } else {
                        final V newValue = mappingFunction.apply(key);
                        return newValue != null ? valueRelease(tableL, valuePos, newValue) : this.defVal;
                    }
                }

                findPos = castHash;
                for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                    if (behavior.equals(key, (K) currKey)) {
                        final int valuePos;
                        final Object currValue = tableL[valuePos = findPos + 1];
                        if (currValue != null) {
                            return (V) currValue;
                        } else {
                            final V newValue = mappingFunction.apply(key);
                            return newValue != null ? valueRelease(tableL, valuePos, newValue) : this.defVal;
                        }
                    }
                }

                final V newValue = mappingFunction.apply(key);
                if (newValue != null) {
                    tableL[findPos + 1] = newValue;
                    keyRelease(tableL, findPos, key);
                    sub.checkExpand(tableL);
                    return newValue;
                }
            }
            return this.defVal;
        }
    }

    public V computeIfPresent(@NotNull K key, @NotNull BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K, V> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return this.defVal;
        final int castHash = fetchHash(hash);


        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    final Object resultOri = valueAcquire(tableL, findPos + 1);
                    if (keyAcquire(tableL, findPos) == currKey) {
                        if (resultOri != null) {
                            findKey = (K) currKey;
                            break;
                        } else {
                            return this.defVal;
                        }
                    }

                    final Object resultMov = valueAcquire(tableL, (findPos = (findPos - 2) & maskL) + 1);
                    if (keyAcquire(tableL, findPos) == currKey) {
                        if (resultMov != null) {
                            findKey = (K) currKey;
                            break;
                        } else {
                            return this.defVal;
                        }
                    }

                    findPos = ~findPos;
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
                            findKey == tableL[realFindPos] || key == tableL[realFindPos]
                                    || findKey == tableL[realFindPos = (realFindPos - 2) & maskL] || key == tableL[realFindPos])) {
                        final int valuePos;
                        final Object currValue;
                        if ((currValue = tableL[valuePos = realFindPos + 1]) != null) {
                            final V newValue = remappingFunction.apply(key, (V) currValue);
                            if (newValue != null) {
                                return valueRelease(tableL, valuePos, newValue);
                            }
                            sub.removeAt(tableL, realFindPos);
                        }
                        return this.defVal;
                    }

                    findPos = castHash;
                    for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                        if (behavior.equals(key, (K) currKey)) {
                            final int valuePos;
                            final Object currValue;
                            if ((currValue = tableL[valuePos = findPos + 1]) != null) {
                                final V newValue = remappingFunction.apply(key, (V) currValue);
                                if (newValue != null) {
                                    return valueRelease(tableL, valuePos, newValue);
                                }
                                sub.removeAt(tableL, findPos);
                            }
                            return this.defVal;
                        }
                    }
                }
            }
            return this.defVal;
        }
    }

    public V compute(@NotNull K key, @NotNull BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K, V> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    if (keyAcquire(tableL, findPos) == currKey
                            || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                        findKey = (K) currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                if (findKey != ((K) NULL_SLOT) && (
                        findKey == tableL[findPos] || key == tableL[findPos]
                                || findKey == tableL[findPos = (findPos - 2) & maskL] || key == tableL[findPos])) {
                    final int valuePos;
                    final V newValue = remappingFunction.apply(key, (V) tableL[valuePos = findPos + 1]);
                    if (newValue != null) {
                        return valueRelease(tableL, valuePos, newValue);
                    }
                    sub.removeAt(tableL, findPos);
                    return this.defVal;
                }

                findPos = castHash;
                for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                    if (behavior.equals(key, (K) currKey)) {
                        final int valuePos;
                        final V newValue = remappingFunction.apply(key, (V) tableL[valuePos = findPos + 1]);
                        if (newValue != null) {
                            return valueRelease(tableL, valuePos, newValue);
                        }
                        sub.removeAt(tableL, findPos);
                        return this.defVal;
                    }
                }

                final V newValue = remappingFunction.apply(key, null);
                if (newValue != null) {
                    tableL[findPos + 1] = newValue;
                    keyRelease(tableL, findPos, key);
                    sub.checkExpand(tableL);
                    return newValue;
                }
            }
            return this.defVal;
        }
    }

    protected V in_merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction, HashBehavior<K> behavior, boolean keepNull) {
        final long hash;
        SubMap<K, V> sub = this.subInit(behavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    if (keyAcquire(tableL, findPos) == currKey
                            || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                        findKey = (K) currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                if (findKey != ((K) NULL_SLOT) && (
                        findKey == tableL[findPos] || key == tableL[findPos]
                                || findKey == tableL[findPos = (findPos - 2) & maskL] || key == tableL[findPos])) {
                    final int valuePos;
                    final V oldValue = (V) tableL[valuePos = findPos + 1];
                    final V newValue = oldValue != null || keepNull ? remappingFunction.apply(oldValue, value) : value;
                    if (newValue != null) {
                        return valueRelease(tableL, valuePos, newValue);
                    }
                    sub.removeAt(tableL, findPos);
                    return this.defVal;
                }

                findPos = castHash;
                for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                    if (behavior.equals(key, (K) currKey)) {
                        final int valuePos;
                        final V oldValue = (V) tableL[valuePos = findPos + 1];
                        final V newValue = oldValue != null || keepNull ? remappingFunction.apply(oldValue, value) : value;
                        if (newValue != null) {
                            return valueRelease(tableL, valuePos, newValue);
                        }
                        sub.removeAt(tableL, findPos);
                        return this.defVal;
                    }
                }
                tableL[findPos + 1] = value;
                keyRelease(tableL, findPos, key);
                sub.checkExpand(tableL);
            }
            return value;
        }
    }

    public V merge(@NotNull K key, @NotNull V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        checkKey(key);
        return this.in_merge(key, value, remappingFunction, this.hashBehavior, false);
    }

    public V update(@NotNull K key, @NotNull Function<? super V, ? extends V> updateFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K, V> sub = this.subInit(behavior = this.hashBehavior, hash = behavior.hashing64(key));
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    if (keyAcquire(tableL, findPos) == currKey
                            || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                        findKey = (K) currKey;
                    }
                    break;
                }
            }

            synchronized (sub) {
                if (sub.nextMap != null) {
                    sub = sub.nextMap;
                    continue;
                }

                if (findKey != ((K) NULL_SLOT) && (
                        findKey == tableL[findPos] || key == tableL[findPos]
                                || findKey == tableL[findPos = (findPos - 2) & maskL] || key == tableL[findPos])) {
                    final int valuePos;
                    final V newValue = updateFunction.apply((V) tableL[valuePos = findPos + 1]);
                    return valueRelease(tableL, valuePos, newValue);
                }

                findPos = castHash;
                for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                    if (behavior.equals(key, (K) currKey)) {
                        final int valuePos;
                        final V newValue = updateFunction.apply((V) tableL[valuePos = findPos + 1]);
                        return valueRelease(tableL, valuePos, newValue);
                    }
                }
                final V newValue = updateFunction.apply(this.defVal);
                tableL[findPos + 1] = newValue;
                keyRelease(tableL, findPos, key);
                sub.checkExpand(tableL);
                return newValue;
            }
        }
    }

    public V remapping(@NotNull K key, @NotNull BiFunction<? super K, ? super V, ? extends K> remappingFunction, @NotNull BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        checkKey(key);

        final HashBehavior<K> behavior;
        final long hash;
        SubMap<K, V> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return this.defVal;
        final int castHash = fetchHash(hash);

        while (true) {
            final int maskL = sub.posMask;
            final Object[] tableL = sub.table;

            K findKey = ((K) NULL_SLOT);
            int findPos = castHash;
            for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); ++findPos) {
                if (behavior.equals(key, (K) currKey)) {
                    if (keyAcquire(tableL, findPos) == currKey
                            || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                        findKey = (K) currKey;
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
                            findKey == tableL[realFindPos] || key == tableL[realFindPos]
                                    || findKey == tableL[realFindPos = (realFindPos - 2) & maskL] || key == tableL[realFindPos])) {
                        final V currValue;
                        final K newKey = remappingFunction.apply(key, currValue = (V) tableL[realFindPos + 1]);
                        final boolean sameKey = behavior.equals(newKey, key);

                        if (newKey == null || !sameKey) sub.removeAt(tableL, realFindPos);
                        if (newKey == null) return this.defVal;
                        if (sameKey) return currValue;

                        return this.in_merge(newKey, currValue, mergeFunction, behavior, true);
                    }

                    findPos = castHash;
                    for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                        if (behavior.equals(key, (K) currKey)) {
                            final V currValue;
                            final K newKey = remappingFunction.apply(key, currValue = (V) tableL[findPos + 1]);
                            final boolean sameKey = behavior.equals(newKey, key);

                            if (newKey == null || !sameKey) sub.removeAt(tableL, findPos);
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

    public void swap(@NotNull Map<K, V> source) {
        final Map<K, V> tmp = new ObjObjLinearProbingHashMap<>(source);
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
        SubMap<K, V> subA, subB;
        if ((subA = this.subOpaque(behavior = this.hashBehavior, hashA = behavior.hashing64(from))) != null && subA != INIT_SUB
                && (subB = this.subOpaque(behavior, hashB = behavior.hashing64(to))) != null && subB != INIT_SUB) {
            while (true) {
                synchronized (subA) {
                    if (subA.nextMap != null) {
                        subA = subA.nextMap;
                        continue;
                    }

                    final int posA;
                    final Object[] tableAL;
                    if ((posA = subA.find(tableAL = subA.table, behavior, from, fetchHash(hashA))) < 0) return false;

                    while (true) {
                        synchronized (subB) {
                            if (subB.nextMap != null) {
                                subB = subB.nextMap;
                                continue;
                            }

                            final int posB;
                            final Object[] tableBL;
                            if ((posB = subB.find(tableBL = subB.table, behavior, from, fetchHash(hashB))) < 0) return false;
                            final int valueAPos, valueBPos;
                            final Object tmpValue = tableAL[valueAPos = posA + 1];
                            valueRelease(tableAL, valueAPos, tableBL[valueBPos = posB + 1]);
                            valueRelease(tableBL, valueBPos, tmpValue);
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
        final SubMap<K, V> sub;
        if ((sub = this.subOpaque(behavior = this.hashBehavior, hash = (behavior).hashing64(key))) == null || sub == INIT_SUB) return false;

        final int maskL = sub.posMask;
        final Object[] tableL = sub.table;
        Object currKey;
        for (int pos = fetchHash(hash); (currKey = keyAcquire(tableL, pos &= maskL)) != ((K) NULL_SLOT); pos += 2) {
            if (behavior.equals(key, (K) currKey)) {
                return true;
            }
        }
        return false;
    }

    public boolean containsValue(Object value) {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            final Object[] tableL;
            final int limit = (tableL = sub.table).length;
            for (int pos = limit - 2; pos > -1; pos -= 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    final Object findValue = valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) != currKey) continue;
                    if (Objects.equals(value, findValue)) return true;
                }
            }
        }
        return false;
    }

    public void forEach(@NotNull BiConsumer<? super K, ? super V> action) {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final Object[] tableL;
            final int limit = (tableL = sub.table).length;
            for (int pos = limit - 2; pos > -1 && remainingL > 0; pos -= 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final Object findValue = valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) != currKey) continue;
                    action.accept((K) currKey, (V) findValue);
                }
            }
        }
    }

    public void replaceAll(@NotNull BiFunction<? super K, ? super V, ? extends V> function) {
        final HashBehavior<K> behavior = this.hashBehavior;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final Object[] tableL;
            final int limit = (tableL = sub.table).length;
            for (int pos = limit - 2; pos > -1 && remainingL > 0; pos -= 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) == ((K) NULL_SLOT)) continue;
                --remainingL;
                final long hash = behavior.hashing64(currKey);
                while (true) {
                    final V findValue = (V) valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) != currKey) break;
                    if (this.in_replaceMatch(currKey, function.apply((K) currKey, findValue),
                            findValue, true, behavior, hash)) {
                        break;
                    }
                }
            }
        }
    }

    public void removeIf(@NotNull BiPredicate<? super K, ? super V> filter) {
        final HashBehavior<K> behavior = this.hashBehavior;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final Object[] tableL;
            final int limit = (tableL = sub.table).length;
            for (int pos = limit - 2; pos > -1 && remainingL > 0; pos -= 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) == ((K) NULL_SLOT)) continue;

                --remainingL;
                final long hash = behavior.hashing64(currKey);
                while (true) {
                    final V findValue = (V) valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) != currKey) break;
                    if (filter.test((K) currKey, findValue) && this.in_replaceMatch(currKey, findValue,
                            null, false, behavior, hash)) {
                        break;
                    }
                }
            }
        }
    }

    public void putAll(@NotNull Map<? extends K, ? extends V> m) {
        if (m == this || m.isEmpty()) return;
        m.forEach(this::put);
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
        return toIntLimit(this.capacity64());
    }

    public long capacity64() {
        long result = 0L;
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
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
            final SubMap<K, V> sub;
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
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) result += sub.size();
        }
        return result;
    }

    public boolean isEmpty() {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB && !sub.isEmpty()) return false;
        }
        return true;
    }

    @NotNull
    public ObjSet<K> keySet() {
        return new KeySet();
    }

    @NotNull
    public ObjCollection<V> values() {
        return new ValueCollection();
    }

    @NotNull
    public EntrySetExt<ObjObjMap.Entry<K, V>> entrySetRaw() {
        return new MapEntrySet();
    }

    public SubMap<K, V>[] mapTable() {
        return this.mapTable;
    }

    public void clear() {
        final int mapLimit = this.mapTable.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.clear();
        }
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K, V>[] mapL = this.mapTable;
        final int splitCapacity = Math.max(newCapacity / mapL.length, 2);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) != null && sub != INIT_SUB) sub.clear(splitCapacity);
        }
    }

    public void clear64(long newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        final SubMap<K, V>[] mapL = this.mapTable;
        final int splitCapacity = (int) Math.min(Math.max(newCapacity / mapL.length, 2), HashContainer.MAXIMUM_HALF_CAPACITY);
        final int mapLimit = mapL.length;
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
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
            final SubMap<K, V> sub;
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
                    final V srcValue = (V) entry.getValue();

                    final long hash;
                    final SubMap<K, V> sub;
                    if ((sub = this.subOpaque(behavior, hash = behavior.hashing64(srcKey))) == null) return false;

                    final Object[] tableL;
                    final int currPos = sub.find(tableL = sub.table, behavior, srcKey, fetchHash(hash));
                    if (currPos < 0) return false;

                    if (!Objects.equals(srcValue, tableL[currPos + 1])) return false;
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
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;
            sub.fetchString(sb);
        }
        sb.append('}');
        return sb.toString();
    }

    private void writeObject(java.io.ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();

        out.writeLong(this.size64());
        for (SubMap<K, V> sub : this.mapTable) {
            if (sub == null || sub == INIT_SUB || sub.isEmpty()) continue;
            final Object[] tableL;
            final int limit = (tableL = sub.table).length;
            for (int pos = 0; pos < limit; pos += 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    out.writeObject(currKey);
                    out.writeObject(tableL[pos + 1]);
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
        if (this.subMapInitSize < 2 || this.subMapInitSize > HashContainer.MAXIMUM_HALF_CAPACITY) throw new StreamCorruptedException();
        this.mapTable = (SubMap<K, V>[]) new SubMap<?, ?>[shards];

        final long avgCap = size / shards;
        if (avgCap > HashContainer.MAXIMUM_HALF_CAPACITY) throw new StreamCorruptedException();
        final int initSize = InternalCollectionUtil.getCapacityPOT((int) avgCap);
        final HashBehavior<K> behavior = this.hashBehavior;
        for (long i = 0; i < size; i++) {
            final Object currKey = in.readObject();
            final Object currValue = in.readObject();

            final long hash;
            final int pos;
            final SubMap<K, V> sub = this.subInit(this.getSubMapIndex(hash = behavior.hashing64(currValue)), initSize);
            final Object[] keyL;
            if ((pos = sub.find(keyL = sub.table, behavior, currKey, fetchHash(hash))) < 0) {
                sub.insert(keyL, pos, (K) currKey, (V) currValue);
            } else {
                InternalCollectionUtil.SerialCheck.ioCheckKeyIsDuplicate(currKey);
            }
        }
        UNSAFE.fullFence();
    }

    protected <T> T[] toObjArray(T[] a, int sizeL, BiFunction<? super K, ? super V, Object> function) {
        if (sizeL < 1) return a;

        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        int idx = 0;
        final int mapLimit = this.mapTable.length;
        scan:
        for (int i = 0; i < mapLimit; i++) {
            final SubMap<K, V> sub;
            if ((sub = subOpaque(i)) == null || sub == INIT_SUB || sub.isEmpty()) continue;

            int remainingL = sub.size();
            final Object[] tableL;
            final int limit = (tableL = sub.table).length;
            for (int pos = limit - 2; pos > -1 && remainingL > 0; pos -= 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final Object findValue = valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) != currKey) continue;
                    a[idx++] = (T) function.apply((K) currKey, (V) findValue);
                    if (idx == sizeL) break scan;
                }
            }
        }
        if (a.length > idx) a[idx] = null;
        return a;
    }

    protected Object[] toObjArray(BiFunction<? super K, ? super V, Object> function) {
        final int sizeL = this.size();
        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        return this.toObjArray(new Object[sizeL], sizeL, function);
    }

    protected <T> T[] toObjArray(T[] a, BiFunction<? super K, ? super V, Object> function) {
        final int sizeL = this.size();
        if (sizeL > Container.MAXIMUM_CAPACITY) throw new OutOfMemoryError("Size overflow.");
        return this.toObjArray(a.length < sizeL ? InternalCollectionUtil.newEmptyArray(a, sizeL) : a, sizeL, function);
    }

    public static class SubMap<K, V> implements HashContainer<K> {
        protected final int mapIdx;
        protected int size = 0;
        protected final int threshold;
        protected final int posMask;
        protected final Object[] table;
        protected final ObjObjLinearProbingShardConcurrentHashMap<K, V> parent;
        protected SubMap<K, V> nextMap = null;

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
            this.table = null;
            this.parent = null;
        }

        protected SubMap(int mapIdx, int initCap, final ObjObjLinearProbingShardConcurrentHashMap<K, V> parent) {
            this.mapIdx = mapIdx;
            this.threshold = InternalCollectionUtil.getHashTableThreshold(initCap, parent.loadFactor,false);
            final int fullCap = initCap << 1;
            this.posMask = (fullCap - 1) & 0x7ffffffe;
            this.table = new Object[fullCap];
            this.parent = parent;
        }

        protected SubMap(final SubMap<K, V> oldMap, int newCap, final Object[] newTable) {
            this.mapIdx = oldMap.mapIdx;
            this.size = oldMap.size;
            this.threshold = InternalCollectionUtil.getHashTableThreshold(newCap >> 1, oldMap.parent.loadFactor,false);
            this.posMask = (newCap - 1) & 0x7ffffffe;
            this.table = newTable;
            this.parent = oldMap.parent;
            oldMap.nextMap = this;
        }

        public void in_resize(int newCapacity) {
            final ObjObjLinearProbingShardConcurrentHashMap<K, V> parentL = this.parent;
            final int minSize = InternalCollectionUtil.getHashTableCapacityHalf(this.size + 1,
                    parentL.loadFactor),
                    newTargetCap = InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(newCapacity)),
                    newCap = Math.max(minSize, Math.max(newTargetCap, 2)) << 1;
            final Object[] oldTable;
            if (newCap == (oldTable = this.table).length) return;

            final int newMask = (newCap - 1) & 0x7ffffffe;
            final Object[] newTable = new Object[newCap];

            if (this.size > 0) {
                final int oldCap = oldTable.length;
                for (int i = 0; i < oldCap; i += 2) {
                    final Object currKey;
                    if ((currKey = oldTable[i]) != ((K) NULL_SLOT)) {
                        int pos = fetchHash(parentL.hashBehavior.hashing64(currKey)) & newMask;
                        while (oldTable[pos] != ((K) NULL_SLOT)) {
                            pos = (pos + 2) & newMask;
                        }
                        oldTable[pos] = currKey;
                        oldTable[pos + 1] = oldTable[i + 1];
                    }
                }
            }

            this.parent.subUpdate(new SubMap<>(this, newCap, newTable));
        }

        public void resize(int newCapacity) {
            if (newCapacity < 1) throw new IllegalArgumentException("Not a valid size: '" + newCapacity + '\'');
            synchronized (this) {
                this.in_resize(newCapacity);
            }
        }

        public void reserve(int newMaxSize) {
            if (newMaxSize < 1) throw new IllegalArgumentException("Not a valid size: '" + newMaxSize + '\'');
            this.resize(InternalCollectionUtil.getHashTableCapacityHalf(newMaxSize, this.parent.loadFactor));
        }

        protected V removeAt(final Object[] tableL, int currPos) {
            final int valuePos;
            final Object result = tableL[valuePos = currPos + 1];
            valueRelease(tableL, valuePos, this.parent.defVal);

            final int maskL = this.posMask;
            int lastHole = -1;
            Object currKey;
            for (int holePos = currPos, nextPos = holePos, dist = 2; (currKey = keyAcquire(tableL, nextPos = (nextPos + 2) & maskL)) != ((K) NULL_SLOT); dist += 2) {
                if (((nextPos - (fetchHash(this.parent.hashBehavior.hashing64(currKey)) & maskL)) & maskL) >= dist) {
                    final int nextValuePos;
                    keyRelease(tableL, holePos, currKey);
                    valueRelease(tableL, holePos, tableL[nextValuePos = nextPos + 1]);
                    valueRelease(tableL, nextValuePos, null);
                    holePos = lastHole = nextPos;
                    dist = 0;
                }
            }
            keyRelease(tableL, lastHole != -1 ? lastHole : currPos, ((K) NULL_SLOT));
            this.sizeDec();
            return (V) result;
        }

        protected void checkExpand(final Object[] tableL) {
            if (this.sizeInc() >= this.threshold) this.in_resize(InternalCollectionUtil.expandHashArrayHalf(tableL.length >>> 1));
        }

        protected int find(final Object[] tableL, final HashBehavior<K> behavior, Object key, int castHash) {
            int pos = castHash;
            for (Object currKey; (currKey = tableL[pos &= this.posMask]) != ((K) NULL_SLOT); pos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    return pos;
                }
            }
            return ~pos;
        }

        protected V insert(final Object[] tableL, int pos, final K key, final V value) {
            final int realPos;
            tableL[(realPos = ~pos) + 1] = value;
            keyRelease(tableL, realPos, key);
            this.checkExpand(tableL);
            return value;
        }

        protected V reversedGet(final Object[] tableL, Object key, int pos, int limit, V defaultValue) {
            for (Object currKey; (currKey = tableL[pos]) != ((K) NULL_SLOT) && pos != limit; pos = (pos - 2) & this.posMask) {
                if (currKey == key) {
                    final Object result = valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) == currKey) return (V) result;
                }
            }
            return defaultValue;
        }

        protected boolean reversedMatch(final Object[] tableL, Object key, Object value, int pos, int limit) {
            for (Object currKey; (currKey = tableL[pos]) != ((K) NULL_SLOT) && pos != limit; pos = (pos - 2) & this.posMask) {
                if (currKey == key) {
                    final Object result = valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) == currKey) return Objects.equals(value, result);
                }
            }
            return false;
        }

        public int capacity() {
            return this.table.length >>> 1;
        }

        public int remaining() {
            return this.threshold - this.size() + 1;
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

        public Object[] table() {
            return this.table;
        }

        protected void in_clear(int newCapacity, boolean resize) {
            synchronized (this) {
                if (resize && this.table.length == newCapacity && this.isEmpty()) return;
                final Object[] newKey = new Object[newCapacity];
                this.size = 0;
                this.parent.subUpdate(new SubMap<>(this, newCapacity, newKey));
            }
        }

        public void clear() {
            if (this.isEmpty()) return;
            this.in_clear(this.table.length, false);
        }

        public void clear(int newCapacity) {
            if (newCapacity < 0) throw new IllegalArgumentException();
            this.in_clear(InternalCollectionUtil.checkHashCapacityHalf(InternalCollectionUtil.getCapacityPOT(Math.max(newCapacity, 2))) << 1, true);
        }

        public int hashCode() {
            if (this.isEmpty()) return 0;

            int result = 0;
            int remainingL = this.size();
            final Object[] tableL;
            final int limit = (tableL = this.table).length;
            for (int pos = limit - 2; pos > -1 && remainingL > 0; pos -= 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final Object findValue = valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) != currKey) continue;
                    result += Objects.hashCode(currKey) ^ Objects.hashCode(findValue);
                }
            }
            return result;
        }

        protected void fetchString(StringBuilder sb) {
            int remainingL = this.size();
            final Object[] tableL;
            final int limit = (tableL = this.table).length;
            for (int pos = limit - 2; pos > -1 && remainingL > 0; pos -= 2) {
                final Object currKey;
                if ((currKey = tableL[pos]) != ((K) NULL_SLOT)) {
                    --remainingL;
                    final Object findValue = valueAcquire(tableL, pos + 1);
                    if (keyAcquire(tableL, pos) != currKey) continue;
                    if (sb.length() > 1) sb.append(',').append(' ');
                    sb.append(currKey != this.parent ? currKey : "(this Map)")
                            .append('=')
                            .append(findValue != this.parent ? findValue : "(this Map)");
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

    protected class Node implements ObjObjMap.Entry<K, V> {
        protected K tmpKey;
        protected V tmpValue;

        protected Node update(K tmpKey, V tmpValue) {
            this.tmpKey = tmpKey;
            this.tmpValue = tmpValue;
            return this;
        }

        protected Node() {}

        protected Node(K tmpKey, V tmpValue) {
            this.tmpKey = tmpKey;
            this.tmpValue = tmpValue;
        }

        public K getKey() {
            return this.tmpKey;
        }

        public V getValue() {
            return this.tmpValue;
        }

        public V setValue(V newValue) {
            final V result = this.tmpValue;
            this.tmpValue = newValue;
            ObjObjLinearProbingShardConcurrentHashMap.this.put(this.tmpKey, newValue);
            return result;
        }

        public String toString() {
            return this.tmpKey + "=" + this.tmpValue;
        }

        public int hashCode() {
            return Objects.hashCode(this.tmpKey) ^ Objects.hashCode(this.tmpValue);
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
        protected SubMap<K, V> sub = null;

        protected int scanNextMap(int start) {
            SubMap<K, V> findMap = null;
            final int limitL = this.mapLimit;
            int findMapIdx;
            for (findMapIdx = start; findMapIdx < limitL; findMapIdx++) {
                final SubMap<K, V> currMap;
                if ((currMap = ObjObjLinearProbingShardConcurrentHashMap.this.subOpaque(findMapIdx)) != null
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
        protected V pickValue = null;
        protected V nextValue = null;

        protected MapIterator() {
            this.mapLimit = ObjObjLinearProbingShardConcurrentHashMap.this.mapTable.length;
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
                final Object[] tableL = this.sub.table;
                for (findPos = findPos < 0 ? tableL.length - 2 : findPos; findPos > -1 && remainingL > 0; findPos -= 2) {
                    Object currKey;
                    if ((currKey = tableL[findPos]) != ((K) NULL_SLOT)) {
                        --this.remaining;
                        final Object findValue = valueAcquire(tableL, findPos + 1);
                        if (keyAcquire(tableL, findPos) != currKey) continue;
                        --findPos;
                        this.nextValue = (V) findValue;
                        findKey = (K) currKey;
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
            ObjObjLinearProbingShardConcurrentHashMap.this.remove(pickKeyL, this.pickValue);
        }

        protected abstract void consumerProxy(C action, K key, V value);

        public void forEachRemaining(@NotNull C action) {
            K lastKey;
            V lastValue = this.nextValue;
            if ((lastKey = this.nextKey) != ((K) NULL_SLOT)) {
                this.consumerProxy(action, lastKey, lastValue);
            } else {
                return;
            }

            int findPos = this.pos, remainingL = this.remaining;
            if (remainingL < 0) remainingL = Integer.MAX_VALUE;
            for (int currMapIdx = this.mapIdx; currMapIdx < this.mapLimit; currMapIdx = this.scanNextMap(currMapIdx + 1)) {
                if (remainingL == Integer.MAX_VALUE) remainingL = this.sub.size();
                final Object[] tableL = this.sub.table;
                for (findPos = findPos < 0 ? (tableL.length - 2) : findPos; findPos > -1 && remainingL > 0; findPos -= 2) {
                    Object currKey;
                    if ((currKey = tableL[findPos]) != ((K) NULL_SLOT)) {
                        --remainingL;
                        final Object findValue = valueAcquire(tableL, findPos + 1);
                        if (keyAcquire(tableL, findPos) != currKey) continue;
                        this.consumerProxy(action, lastKey = (K) currKey, lastValue = (V) findValue);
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
            this.estSize = ObjObjLinearProbingShardConcurrentHashMap.this.size64();
            return this.mapLimit = ObjObjLinearProbingShardConcurrentHashMap.this.mapTable.length;
        }

        protected int getTableLimit(final Object[] tableL) {
            final int newLimit;
            if ((newLimit = this.limitCap) > -1) return newLimit;
            return tableL != null ? tableL.length : 0;
        }

        protected abstract S splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<C, S> parent);

        public S trySplit() {
            final int currMapLimit = this.getMapLimit(), currMapIdx = this.getMapIdx(), midMapIdx = (currMapIdx + currMapLimit) >>> 1;
            if (currMapIdx >= currMapLimit) return null;
            if (currMapIdx < midMapIdx) {
                return this.splitProxy(this.mapLimit = midMapIdx, currMapLimit, 0, -1, this.estSize >>>= 1, null);
            } else {
                final SubMap<K, V> currSub;
                if ((currSub = this.sub) == null) return null;
                final int newTableLimit = this.getTableLimit(currSub.table) >>> 1, newTableIdx = this.index, midTableIdx = (newTableIdx + newTableLimit) >>> 1;
                return newTableIdx < midTableIdx ? this.splitProxy(currMapIdx, currMapLimit, newTableIdx, (this.index = midTableIdx) << 1, this.estSize >>>= 1, this) : null;
            }
        }

        protected abstract void consumerProxy(C action, K key, V value);

        public boolean tryAdvance(@NotNull C action) {
            final int mapLimit = this.getMapLimit();
            int idxL = this.index << 1;
            for (int currMapIdx = this.getMapIdx(); currMapIdx < mapLimit; currMapIdx = this.scanNextMap(currMapIdx + 1)) {
                final Object[] tableL;
                for (final int limit = this.getTableLimit(tableL = this.sub.table); idxL < limit; idxL += 2) {
                    Object currKey;
                    if ((currKey = tableL[idxL]) != ((K) NULL_SLOT)) {
                        final Object findValue = valueAcquire(tableL, idxL + 1);
                        if (keyAcquire(tableL, idxL) != currKey) continue;
                        this.consumerProxy(action, (K) currKey, (V) findValue);
                        this.index = (idxL + 2) >>> 1;
                        return true;
                    }
                }
                idxL = 0;
            }
            return false;
        }

        public void forEachRemaining(@NotNull C action) {
            final int mapLimit = this.getMapLimit();
            int idxL = this.index << 1;
            for (int currMapIdx = this.getMapIdx(); currMapIdx < mapLimit; currMapIdx = this.scanNextMap(currMapIdx + 1)) {
                final Object[] tableL;
                for (final int limit = this.getTableLimit(tableL = this.sub.table); idxL < limit; idxL += 2) {
                    Object currKey;
                    if ((currKey = tableL[idxL]) != ((K) NULL_SLOT)) {
                        final Object findValue = valueAcquire(tableL, idxL + 1);
                        if (keyAcquire(tableL, idxL) != currKey) continue;
                        this.consumerProxy(action, (K) currKey, (V) findValue);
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

        protected void consumerProxy(Consumer<? super K> action, K key, V value) {
            action.accept(key);
        }
    }

    protected class ValueIterator extends MapIterator<Consumer<? super V>> implements Iterator<V> {
        public V next() {
            return this.advance().pickValue;
        }

        protected void consumerProxy(Consumer<? super V> action, K key, V value) {
            action.accept(value);
        }
    }

    protected class MapEntryIterator extends MapIterator<Consumer<? super ObjObjMap.Entry<K, V>>> implements Iterator<ObjObjMap.Entry<K, V>> {
        public ObjObjMap.Entry<K, V> next() {
            this.advance();
            return new Node(this.pickKey, this.pickValue);
        }

        protected void consumerProxy(Consumer<? super ObjObjMap.Entry<K, V>> action, K key, V value) {
            action.accept(new Node(key, value));
        }
    }

    protected class MapEntryViewIterator extends MapIterator<Consumer<? super ObjObjMap.Entry<K, V>>> implements Iterator<ObjObjMap.Entry<K, V>> {
        protected final Node tmpEntry = new Node();

        public ObjObjMap.Entry<K, V> next() {
            this.advance();
            return this.tmpEntry.update(this.pickKey, this.pickValue);
        }

        protected void consumerProxy(Consumer<? super ObjObjMap.Entry<K, V>> action, K key, V value) {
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

        protected void consumerProxy(Consumer<? super K> action, K key, V value) {
            action.accept(key);
        }
    }

    protected class ValueSpliterator extends MapSpliterator<Consumer<? super V>, Spliterator<V>> implements Spliterator<V> {
        protected ValueSpliterator() {
            super();
        }

        protected ValueSpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super V>, Spliterator<V>> parent) {
            super(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected Spliterator<V> splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super V>, Spliterator<V>> parent) {
            return new ValueSpliterator(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected void consumerProxy(Consumer<? super V> action, K key, V value) {
            action.accept(value);
        }

        public int characteristics() {
            return Spliterator.NONNULL | Spliterator.CONCURRENT;
        }
    }

    protected class MapEntrySpliterator extends MapSpliterator<Consumer<? super ObjObjMap.Entry<K, V>>, Spliterator<ObjObjMap.Entry<K, V>>> implements Spliterator<ObjObjMap.Entry<K, V>> {
        protected MapEntrySpliterator() {
            super();
        }

        protected MapEntrySpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjObjMap.Entry<K, V>>, Spliterator<ObjObjMap.Entry<K, V>>> parent) {
            super(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected Spliterator<ObjObjMap.Entry<K, V>> splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjObjMap.Entry<K, V>>, Spliterator<ObjObjMap.Entry<K, V>>> parent) {
            return new MapEntrySpliterator(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected void consumerProxy(Consumer<? super ObjObjMap.Entry<K, V>> action, K key, V value) {
            action.accept(new Node(key, value));
        }
    }

    protected class MapEntryViewSpliterator extends MapSpliterator<Consumer<? super ObjObjMap.Entry<K, V>>, Spliterator<ObjObjMap.Entry<K, V>>> implements Spliterator<ObjObjMap.Entry<K, V>> {
        protected final Node tmpEntry = new Node();

        protected MapEntryViewSpliterator() {
            super();
        }

        protected MapEntryViewSpliterator(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjObjMap.Entry<K, V>>, Spliterator<ObjObjMap.Entry<K, V>>> parent) {
            super(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected Spliterator<ObjObjMap.Entry<K, V>> splitProxy(int mapIdx, int mapLimit, int index, int limitCap, long estSize, final MapSpliterator<Consumer<? super ObjObjMap.Entry<K, V>>, Spliterator<ObjObjMap.Entry<K, V>>> parent) {
            return new MapEntryViewSpliterator(mapIdx, mapLimit, index, limitCap, estSize, parent);
        }

        protected void consumerProxy(Consumer<? super ObjObjMap.Entry<K, V>> action, K key, V value) {
            action.accept(this.tmpEntry.update(key, value));
        }
    }

    protected class KeySet extends AbstractObjSet<K> implements JumboContainer {
        public void resize(int newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.resize(newCapacity);
        }

        public void resize64(long newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.resize64(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLinearProbingShardConcurrentHashMap.this.reserve(newMaxSize);
        }

        public void reserve64(long newMaxSize) {
            ObjObjLinearProbingShardConcurrentHashMap.this.reserve64(newMaxSize);
        }

        public void shrink() {
            ObjObjLinearProbingShardConcurrentHashMap.this.shrink();
        }

        public boolean contains(@NotNull Object o) {
            return ObjObjLinearProbingShardConcurrentHashMap.this.containsKey(o);
        }

        public boolean removeElement(@NotNull Object o) {
            checkKey(o);

            final HashBehavior<K> behavior;
            final long hash;
            SubMap<K, V> sub;
            if ((sub = ObjObjLinearProbingShardConcurrentHashMap.this.subOpaque(
                    behavior = ObjObjLinearProbingShardConcurrentHashMap.this.hashBehavior,
                    hash = behavior.hashing64(o))) == null || sub == INIT_SUB) return false;
            final int castHash = fetchHash(hash);

            while (true) {
                final int maskL = sub.posMask;
                final Object[] tableL = sub.table;

                K findKey = ((K) NULL_SLOT);
                int findPos = castHash;
                for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                    if (behavior.equals(o, (K) currKey)) {
                        if (keyAcquire(tableL, findPos) == currKey
                                || keyAcquire(tableL, findPos = (findPos - 2) & maskL) == currKey) {
                            findKey = (K) currKey;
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
                                findKey == tableL[realFindPos] || o == tableL[realFindPos]
                                        || findKey == tableL[realFindPos = (realFindPos - 2) & maskL] || o == tableL[realFindPos])) {
                            sub.removeAt(tableL, realFindPos);
                            return true;
                        }

                        findPos = castHash;
                        for (Object currKey; (currKey = tableL[findPos &= maskL]) != ((K) NULL_SLOT); findPos += 2) {
                            if (behavior.equals(o, (K) currKey)) {
                                sub.removeAt(tableL, realFindPos);
                                return true;
                            }
                        }
                    }
                }
                return false;
            }
        }

        public void forEach(@NotNull Consumer<? super K> action) {
            ObjObjLinearProbingShardConcurrentHashMap.this.forEach((K l_t, V l_u) -> action.accept(l_t));
        }

        public int capacity() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.capacity();
        }

        public long capacity64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.capacity64();
        }

        public int remaining() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.remaining();
        }

        public long remaining64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.remaining64();
        }

        public int size() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.size();
        }

        public long size64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.size64();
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
            ObjObjLinearProbingShardConcurrentHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear(newCapacity);
        }

        public void clear64(long newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear64(newCapacity);
        }

        public boolean isJumbo() {
            return true;
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.toObjArray((l_t, l_v) -> l_t);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLinearProbingShardConcurrentHashMap.this.toObjArray(a, (l_t, l_v) -> l_t);
        }
    }

    protected class ValueCollection extends AbstractObjCollection<V> implements JumboContainer {
        public void resize(int newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.resize(newCapacity);
        }

        public void resize64(long newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.resize64(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLinearProbingShardConcurrentHashMap.this.reserve(newMaxSize);
        }

        public void reserve64(long newMaxSize) {
            ObjObjLinearProbingShardConcurrentHashMap.this.reserve64(newMaxSize);
        }

        public void shrink() {
            ObjObjLinearProbingShardConcurrentHashMap.this.shrink();
        }

        public boolean contains(Object o) {
            return ObjObjLinearProbingShardConcurrentHashMap.this.containsValue(o);
        }

        public void forEach(@NotNull Consumer<? super V> action) {
            ObjObjLinearProbingShardConcurrentHashMap.this.forEach((K l_t, V l_u) -> action.accept(l_u));
        }

        public int capacity() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.capacity();
        }

        public long capacity64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.capacity64();
        }

        public int remaining() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.remaining();
        }

        public long remaining64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.remaining64();
        }

        public int size() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.size();
        }

        public long size64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.size64();
        }

        @NotNull
        public Iterator<V> iterator() {
            return new ValueIterator();
        }

        @NotNull
        public Spliterator<V> spliterator() {
            return new ValueSpliterator();
        }

        public void clear() {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear(newCapacity);
        }

        public void clear64(long newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear64(newCapacity);
        }

        public boolean isJumbo() {
            return true;
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.toObjArray((l_t, l_v) -> l_v);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLinearProbingShardConcurrentHashMap.this.toObjArray(a, (l_t, l_v) -> l_v);
        }
    }

    protected class MapEntrySet extends AbstractObjSet<ObjObjMap.Entry<K, V>> implements EntrySetExt<ObjObjMap.Entry<K, V>>, JumboContainer {
        protected final Node tmpEntry = new Node();

        public void resize(int newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.resize(newCapacity);
        }

        public void resize64(long newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.resize64(newCapacity);
        }

        public void reserve(int newMaxSize) {
            ObjObjLinearProbingShardConcurrentHashMap.this.reserve(newMaxSize);
        }

        public void reserve64(long newMaxSize) {
            ObjObjLinearProbingShardConcurrentHashMap.this.reserve64(newMaxSize);
        }

        public void shrink() {
            ObjObjLinearProbingShardConcurrentHashMap.this.shrink();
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
            final SubMap<K, V> sub;
            if ((sub = ObjObjLinearProbingShardConcurrentHashMap.this.subOpaque(
                    behavior = ObjObjLinearProbingShardConcurrentHashMap.this.hashBehavior,
                    hash = behavior.hashing64(key))) == null || sub == INIT_SUB) return false;

            final int maskL = sub.posMask, castHash;
            final Object[] tableL = sub.table;

            Object currKey;
            for (int pos = castHash = fetchHash(hash); (currKey = tableL[pos &= maskL]) != ((K) NULL_SLOT); pos += 2) {
                if (behavior.equals(key, (K) currKey)) {
                    final Object resultOri = valueAcquire(tableL, pos + 1);
                    final Object oriKey;
                    if ((oriKey = keyAcquire(tableL, pos)) == currKey) return Objects.equals(value, resultOri);

                    final Object resultMov = valueAcquire(tableL, (pos = (pos - 2) & maskL) + 1);
                    final Object movKey;
                    if ((movKey = keyAcquire(tableL, pos)) == currKey) return Objects.equals(value, resultMov);
                    if (oriKey == ((K) NULL_SLOT) || movKey == ((K) NULL_SLOT)) return false;

                    final int limit;
                    return (pos = (pos - 2) & maskL) != (limit = ((castHash & maskL) - 2) & maskL)
                            && sub.reversedMatch(tableL, currKey, value, pos, limit);
                }
            }
            return false;
        }

        public boolean removeElement(Object o) {
            if (!(o instanceof Map.Entry<?, ?>)) return false;
            final Map.Entry<?, ?> entryCast = (Map.Entry<?, ?>) o;
            return ObjObjLinearProbingShardConcurrentHashMap.this.remove(entryCast.getKey(), entryCast.getValue());
        }

        public void forEach(@NotNull Consumer<? super ObjObjMap.Entry<K, V>> action) {
            ObjObjLinearProbingShardConcurrentHashMap.this.forEach((K l_t, V l_u) -> action.accept(new Node(l_t, l_u)));
        }

        public void viewForEach(@NotNull Consumer<? super ObjObjMap.Entry<K, V>> action) {
            ObjObjLinearProbingShardConcurrentHashMap.this.forEach((K l_t, V l_u) -> action.accept(this.tmpEntry.update(l_t, l_u)));
        }

        public int capacity() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.capacity();
        }

        public long capacity64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.capacity64();
        }

        public int remaining() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.remaining();
        }

        public long remaining64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.remaining64();
        }

        public int size() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.size();
        }

        public long size64() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.size64();
        }

        @NotNull
        public Iterator<ObjObjMap.Entry<K, V>> iterator() {
            return new MapEntryIterator();
        }

        @NotNull
        public Iterator<ObjObjMap.Entry<K, V>> viewIterator() {
            return new MapEntryViewIterator();
        }

        @NotNull
        public Spliterator<ObjObjMap.Entry<K, V>> spliterator() {
            return new MapEntrySpliterator();
        }

        @NotNull
        public Spliterator<ObjObjMap.Entry<K, V>> viewSpliterator() {
            return new MapEntryViewSpliterator();
        }

        public void clear() {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear();
        }

        public void clear(int newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear(newCapacity);
        }

        public void clear64(long newCapacity) {
            ObjObjLinearProbingShardConcurrentHashMap.this.clear64(newCapacity);
        }

        public boolean isJumbo() {
            return true;
        }

        @NotNull
        public Object[] toArray() {
            return ObjObjLinearProbingShardConcurrentHashMap.this.toObjArray(Node::new);
        }

        @NotNull
        public <T> T[] toArray(@NotNull T[] a) {
            return ObjObjLinearProbingShardConcurrentHashMap.this.toObjArray(a, Node::new);
        }
    }
}
