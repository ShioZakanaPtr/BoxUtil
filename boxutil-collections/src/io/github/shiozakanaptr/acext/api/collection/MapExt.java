package io.github.shiozakanaptr.acext.api.collection;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * A {@link Map} extension that adds additional map operations on top of the
 * standard {@link Map} contract and shares {@link Container} with map
 * implementations so that capacity and resizing can be controlled uniformly.
 *
 * <p>In addition to the operations inherited from {@link Map}, a
 * {@code MapExt} defines extra map operation methods. These operations
 * complement rather than replace the {@link Map} operations, and may include
 * additional forms of querying and updating mappings as well as capacity-related
 * operations where applicable. Unless otherwise documented by an implementation,
 * their key/value equality semantics are the same as those of {@link Map}.
 * Implementations may provide optimized or primitive-specialized versions of
 * these operations.
 *
 * <p>Methods such as {@link #get(Object)} return
 * {@link #getDefaultReturnValue()} when no mapping exists for a queried key.
 * Implementations may allow this default value to be customized through
 * {@link #setDefaultReturnValue(Object)}.
 *
 * <p>The views exposed by {@link Map#keySet()} and {@link Map#values()} remain
 * subject to the {@link Map} contract, expect {@link Map#entrySet()} will return
 * a set that under {@link EntrySetExt} class, Capacity and resizing behavior,
 * where exposed, follows {@link Container}.
 *
 * <p><b>Null handling:</b> Typically, when a key or value is of a specific
 * primitive type defined by the implementation, {@code null} cannot be
 * represented. In that case the strict bit pattern of the integral value
 * {@code 0} and of the floating-point value {@code +0.0} is used to represent
 * {@code null}, as the annotation
 * {@link io.github.shiozakanaptr.acext.annotation.NotBinaryZero} shown. All
 * other values remain ordinary non-null values. Concrete implementations may
 * impose additional restrictions; consult their documentation.
 *
 * <p><b>Compute methods:</b> The compute-family methods defined by
 * {@link Map}, namely {@code compute}, {@code computeIfAbsent},
 * {@code computeIfPresent} and {@code merge}, pass the value associated with a
 * key to a remapping function and return the resulting value. When the mapped
 * value is a primitive type specialized by the implementation, the return type
 * cannot represent {@code null}. In that case the presence of a mapping is
 * determined only by whether the key is mapped, never by comparing the returned
 * value with {@code null}: a key that has a mapping is always treated as mapped,
 * whatever the mapped value. For a key without a mapping, the
 * {@linkplain #getDefaultReturnValue() default return value} is supplied in
 * place of {@code null}, so the remapping function and any other downstream
 * code receive that user-defined default value directly.
 *
 * <p><b>Optional operations:</b> Some implementations may not support mutation.
 * An implementation that does not support a mutating operation is documented as
 * throwing {@link UnsupportedOperationException} for that operation. Callers
 * should consult the documentation of the concrete implementation for the
 * optional operations it supports.
 *
 * <p><b>Not thread-safe:</b> Unless a concrete implementation documents
 * otherwise, a {@code MapExt} is not safe for concurrent use by multiple
 * threads. External synchronization is required if it is shared between
 * threads.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values
 *
 * @see Map
 * @see Container
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface MapExt<K, V> extends Map<K, V>, Function<K, V>, Container {
    /**
     * Returns the value to which the specified key is mapped, or
     * {@link #getDefaultReturnValue()} if this map contains no mapping for
     * the key.
     *
     * <p>The default implementation delegates to {@link #get(Object)}.
     *
     * @param key the key whose associated value is to be returned
     * @return the value to which the specified key is mapped, or
     *         {@link #getDefaultReturnValue()} if this map contains no mapping
     *         for the key
     */
    default V apply(K key) {
        return this.get(key);
    }

    /**
     * Adds the specified {@code delta} to the value associated with the given key
     * and returns the previous value, or {@link #getDefaultReturnValue()} if the
     * key had no mapping before this call.
     *
     * <p>For reference value types, this default implementation cannot perform
     * arithmetic addition. It exists so that the method can be invoked on any
     * {@code MapExt}, and it stores {@code delta} directly as the new value for
     * the key while returning the previous value, or the default return value when
     * the key was absent.
     *
     * <p><b>Implementation requirements:</b> When the value type is a primitive
     * type specialized by an implementation, that implementation must provide a
     * type-specific {@code getAndAdd} method that performs arithmetic addition,
     * and must also override this method so that calls through the generic entry
     * point perform the same addition. For a {@code Long}-valued specialization,
     * the default implementation should follow:
     *
     * <pre> {@code
     * default Long getAndAdd(Object key, Long delta) {
     *     if (this.containsKey(key)) {
     *         Long oldValue = this.get(key);
     *         this.put((K) key, oldValue + delta);
     *         return oldValue;
     *     }
     *     Long originValue = this.getDefaultReturnValue();
     *     this.put((K) key, originValue + delta);
     *     return originValue;
     * }
     * }</pre>
     *
     * @implSpec
     * The default implementation is equivalent to performing the following steps
     * for this map:
     *
     * <pre> {@code
     * if (containsKey(key)) {
     *     V oldValue = get(key);
     *     put((K) key, delta);
     *     return oldValue;
     * }
     * V originValue = getDefaultReturnValue();
     * put((K) key, delta);
     * return originValue;
     * }</pre>
     *
     * @param key key whose mapped value is to be updated
     * @param delta the value to be added to the current mapped value
     * @return the value previously associated with {@code key}, or
     *         {@link #getDefaultReturnValue()} if {@code key} had no mapping
     * @throws ClassCastException if {@code key} cannot be cast to {@code K}
     * @throws NullPointerException if {@code key} is {@code null} and this map
     *         does not permit null keys
     * @throws UnsupportedOperationException if the {@code put} operation is not
     *         supported by this map
     */
    default V getAndAdd(Object key, V delta) {
        return this.put((K) key, delta);
    }

    /**
     * Updates the mapping for the specified key using the given update function.
     * If the specified key is not already associated with a value, the update
     * function is applied to {@code null}; otherwise, it is applied to the
     * current value. The resulting value is then associated with the specified
     * key, regardless of whether it is {@code null}.
     *
     * <p>If the update function returns {@code null}, the mapping for the
     * specified key is set to {@code null} (if this map permits null values);
     * the mapping is not removed. This differs from
     * {@link Map#compute(Object, java.util.function.BiFunction)}, which removes
     * the mapping when the remapping function returns {@code null}.
     *
     * <p>If the specified key is not present, and this map can also return a
     * default return value, the update function receives that value instead
     * of {@code null}.
     *
     * <p>If the update function itself throws an (unchecked) exception, the
     * exception is rethrown, and the mapping is left unchanged.
     *
     * <p>The update function should not modify this map during computation.
     *
     * @implSpec
     * The default implementation is equivalent to performing the following steps
     * for this map, then returning the resulting value:
     *
     * <pre> {@code
     * V oldValue = containsKey(key) ? get(key) : getDefaultReturnValue();
     * V newValue = updateFunction.apply(oldValue);
     * put(key, newValue);
     * return newValue;
     * }</pre>
     *
     * <p>The default implementation makes no guarantees about synchronization
     * or atomicity properties of this method. Any implementation providing
     * atomicity guarantees must override this method and document its
     * concurrency properties.
     *
     * @param key key whose mapping is to be updated
     * @param updateFunction the function to compute a new value from the current
     *        value, or from {@code null} if the specified key is not present
     * @return the new value associated with the specified key, which may be
     *         {@code null}
     * @throws UnsupportedOperationException if the {@code put} operation is not
     *         supported by this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of the specified key or value
     *         prevents it from being stored in this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of the specified key
     *         or value prevents it from being stored in this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws NullPointerException if {@code updateFunction} is {@code null},
     *         or if the specified key is {@code null} and this map does not
     *         permit null keys
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>),
     *         or if the new value is {@code null} and this map does not permit
     *         null values
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default V update(K key, @NotNull Function<? super V, ? extends V> updateFunction) {
        Objects.requireNonNull(updateFunction);

        V oldValue = this.get(key);
        V newValue = updateFunction.apply(oldValue);
        this.put(key, newValue);
        return newValue;
    }

    /**
     * Remaps the mapping for the specified key. If the specified key is not
     * already associated with a value, returns the default return value.
     * Otherwise, computes a new key from the specified key and its current value
     * using the given remapping function, and associates the current value with
     * the new key, merging with any existing value at the new key using the given
     * merge function when necessary.
     *
     * <p>If the remapping function returns {@code null}, the mapping for the
     * specified key is removed and the default return value is returned. If the
     * remapping function returns the same key, the mapping is left unchanged. If
     * the remapping function returns a different non-{@code null} key, the mapping
     * for the specified key is removed and the current value is associated with the
     * new key. If the new key already has a value, the existing value and the
     * current value are combined using the merge function, even if the existing
     * value is {@code null}.
     *
     * <p>If the merge function returns {@code null}, the mapping for the new key
     * (if any) is removed and the default return value is returned. If either
     * function itself throws an (unchecked) exception, the exception is rethrown.
     *
     * <p>The remapping and merge functions should not modify this map during
     * computation.
     *
     * @implSpec
     * The default implementation is equivalent to performing the following steps
     * for this map, then returning the resulting value:
     *
     * <pre> {@code
     * V def = getDefaultReturnValue();
     * if (!containsKey(key)) return def;
     *
     * V currValue = get(key);
     * K newKey = remappingFunction.apply(key, currValue);
     *
     * if (newKey == null || !Objects.equals(newKey, key))
     *     remove(key);
     * if (newKey == null)
     *     return def;
     * if (!Objects.equals(newKey, key)) {
     *     if (containsKey(newKey)) {
     *         V oldValue = get(newKey);
     *         V newValue = mergeFunction.apply(oldValue, currValue);
     *         if (newValue != null) {
     *             currValue = newValue;
     *         } else {
     *             remove(newKey);
     *             return def;
     *         }
     *     }
     *     put(newKey, currValue);
     * }
     * return currValue;
     * }</pre>
     *
     * <p>The default implementation makes no guarantees about synchronization
     * or atomicity properties of this method. Any implementation providing
     * atomicity guarantees must override this method and document its
     * concurrency properties.
     *
     * @param key key whose mapping is to be remapped
     * @param remappingFunction the function to compute a new key from the
     *        specified key and its current value
     * @param mergeFunction the function to merge an existing value at the new key
     *        with the current value
     * @return the resulting value for the specified key, or the default return
     *         value if the specified key is not present, the remapping function
     *         returns {@code null}, or the merge function returns {@code null}
     * @throws UnsupportedOperationException if the {@code put} or {@code remove}
     *         operation is not supported by this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of the specified key or value
     *         prevents it from being stored in this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of the specified key
     *         or value prevents it from being stored in this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws NullPointerException if {@code remappingFunction} or
     *         {@code mergeFunction} is {@code null}
     */
    default V remapping(K key, @NotNull BiFunction<? super K, ? super V, ? extends K> remappingFunction, @NotNull BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        Objects.requireNonNull(remappingFunction);
        Objects.requireNonNull(mergeFunction);

        V def = this.getDefaultReturnValue();
        if (!this.containsKey(key)) return def;

        V currValue = this.get(key);
        K newKey = remappingFunction.apply(key, currValue);

        if (newKey == null || !Objects.equals(newKey, key)) this.remove(key);
        if (newKey == null) return def;
        if (!Objects.equals(newKey, key)) {
            if (this.containsKey(newKey)) {
                V oldValue = this.get(newKey),
                        newValue = mergeFunction.apply(oldValue, currValue);
                if (newValue != null) {
                    currValue = newValue;
                } else {
                    this.remove(newKey);
                    return def;
                }
            }
            this.put(newKey, currValue);
        }
        return currValue;
    }

    /**
     * Swaps the mappings between this map and the specified map. After this
     * operation, this map contains the mappings previously held by the
     * specified map, and the specified map contains the mappings previously
     * held by this map. If the specified map is the same as this map, the
     * operation has no effect.
     *
     * <p>The specified map must be compatible with this map such that all
     * mappings can be exchanged without altering their keys or values.
     *
     * <p>Unless {@code source} is this map, this operation is a structural
     * modification. Iterators, spliterators, and other traversal objects
     * previously obtained from either map are considered invalid after this
     * operation; their subsequent behavior is unspecified, and they may throw
     * {@link java.util.ConcurrentModificationException}. For maps, previously
     * obtained {@code keySet}, {@code values}, and {@code entrySet} views may
     * remain associated with the map object, but their iterators and contents
     * after the swap are implementation-specific.
     *
     * <p><b>Implementation Note:</b> Implementations may perform the swap by
     * exchanging internal data structures directly instead of transferring
     * mappings one by one. In that case, references to internal data obtained
     * through implementation-specific means (if any) may observe the contents
     * now held by the other map, and previously obtained views or iterators
     * may be invalidated. This interface does not specify the identity,
     * validity, or fail-fast behavior of such views, iterators, or internal
     * references after a swap.
     *
     * @implSpec
     * The default implementation always throws
     * {@link UnsupportedOperationException}.
     *
     * @param source the map whose mappings are to be exchanged with the
     *        mappings of this map
     * @throws NullPointerException if the specified map is {@code null}
     * @throws UnsupportedOperationException if the swap operation is not
     *         supported by this map or the specified map; an implementation
     *         that performs the swap using basic mutation operations may also
     *         throw if those operations are unsupported
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of a key or value in the
     *         specified map prevents it from being stored in this map, or
     *         vice versa
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of a key or value in
     *         the specified map prevents it from being stored in this map, or
     *         vice versa
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default void swap(@NotNull Map<K, V> source) {
        throw new UnsupportedOperationException();
    }

    /**
     * Swaps the values associated with the specified keys. If both keys are
     * present in this map, the value associated with {@code from} is associated
     * with {@code to}, and the value associated with {@code to} is associated
     * with {@code from}; then {@code true} is returned. If either key is not
     * present, this map is left unchanged and {@code false} is returned. If
     * {@code from} and {@code to} are equal, this operation has no effect; it
     * returns {@code true} if that key is present, and {@code false}
     * otherwise.
     *
     * <p>This operation does not change the set of keys in this map, nor does
     * it add or remove any mapping. If both keys are present, only the values
     * associated with them are exchanged. If {@code from} and {@code to} are
     * equal, no mapping is changed.
     *
     * <p>If the {@code put} operation throws an exception after the first
     * value has been stored, the mappings may be left in an inconsistent
     * state. The default implementation makes no guarantees about
     * synchronization or atomicity properties of this method. Any
     * implementation providing atomicity guarantees must override this method
     * and document its concurrency properties.
     *
     * @implSpec
     * The default implementation is equivalent to performing the following
     * steps for this map, then returning the resulting value:
     *
     * <pre> {@code
     * if (!(containsKey(from) && containsKey(to))) {
     *     return false;
     * }
     * V left = get(from);
     * V right = get(to);
     * put(to, left);
     * put(from, right);
     * return true;
     * }</pre>
     *
     * <p>The default implementation makes no guarantees about synchronization
     * or atomicity properties of this method. Any implementation providing
     * atomicity guarantees must override this method and document its
     * concurrency properties.
     *
     * @param from the key whose value is to be exchanged with the value of
     *        {@code to}
     * @param to the key whose value is to be exchanged with the value of
     *        {@code from}
     * @return {@code true} if both keys were present and their values were
     *         exchanged, or if {@code from} equals {@code to} and that key is
     *         present; {@code false} if at least one key was not present
     * @throws NullPointerException if {@code from} or {@code to} is
     *         {@code null} and this map does not permit null keys
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws UnsupportedOperationException if the {@code put} operation is not
     *         supported by this map and both keys are present, including the
     *         case where {@code from} equals {@code to} and that key is present
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of a key or value prevents it
     *         from being stored in this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of a key or value
     *         prevents it from being stored in this map
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default boolean swapAt(K from, K to) {
        if (!(this.containsKey(from) && this.containsKey(to))) return false;
        V left = this.get(from);
        V right = this.get(to);
        this.put(from, right);
        this.put(to, left);
        return true;
    }

    /**
     * Removes all the mappings from this map for which the given filter
     * returns {@code true}. Each mapping is evaluated at most once, in the
     * order returned by the iterator of {@link #entrySet()}, and is removed
     * with {@link java.util.Iterator#remove()}. This method returns {@code true}
     * if at least one mapping was removed, and {@code false} otherwise.
     *
     * <p>Errors or runtime exceptions thrown by the filter are relayed to the
     * caller. As with other fail-fast iterators, structurally modifying this
     * map while the filter is being applied (other than through this method's
     * own removal) makes the result unspecified and may cause a
     * {@link java.util.ConcurrentModificationException}.
     *
     * @implSpec
     * This implementation iterates over {@link #entrySet()}, calls
     * {@code filter.test(key, value)} for each entry, and removes the entry
     * when the predicate returns {@code true}. A flag records whether any
     * removal took place and is returned on completion. If {@code getKey()} or
     * {@code getValue()} reports that the entry is no longer valid by throwing
     * an {@link IllegalStateException}, that exception is wrapped in a
     * {@link java.util.ConcurrentModificationException}.
     *
     * @param filter a predicate which returns {@code true} for mappings to be
     *               removed
     * @return {@code true} if at least one mapping was removed, {@code false}
     *         otherwise
     * @throws NullPointerException if the specified filter is {@code null}
     * @throws UnsupportedOperationException if removal is not supported by
     *         this map's entry-set iterator
     * @throws java.util.ConcurrentModificationException if this map is
     *         structurally modified during iteration, or a visited entry is
     *         no longer associated with this map
     */
    default boolean removeIf(@NotNull BiPredicate<? super K, ? super V> filter) {
        boolean result = false;
        Iterator<MapExt.Entry<K, V>> it = this.entrySet().iterator();
        while (it.hasNext()) {
            MapExt.Entry<K, V> entry = it.next();
            K key;
            V value;
            try {
                key = entry.getKey();
                value = entry.getValue();
            } catch (IllegalStateException e) {
                // this usually means the entry is no longer in the map.
                throw new ConcurrentModificationException(e);
            }
            if (filter.test(key, value)) {
                it.remove();
                result = true;
            }
        }
        return result;
    }

    /**
     * Returns the default return value used when a query does not find a mapping
     * in this container. By default, this value is {@code null} or {@code 0}, but
     * implementations may allow customization via {@link #setDefaultReturnValue(V)}.
     *
     * @return the default return value
     * @see #setDefaultReturnValue(Object)
     */
    default V getDefaultReturnValue() {
        return null;
    }

    /**
     * Sets the default return value used when a query does not find a mapping in
     * this container. This value will be returned by query methods such
     * as {@code get} when the key is absent.
     *
     * @param newDefault the new default return value
     * @return the previous default return value
     * @throws UnsupportedOperationException if this map using a fixed default
     *         return value.
     * @see #getDefaultReturnValue()
     */
    default V setDefaultReturnValue(@Nullable V newDefault) {
        throw new UnsupportedOperationException();
    }

    /**
     * {@inheritDoc}
     *
     * @see SetExt
     */
    @NotNull
    SetExt<K> keySet();

    /**
     * {@inheritDoc}
     *
     * @see CollectionExt
     */
    @NotNull
    CollectionExt<V> values();

    /**
     * {@inheritDoc}
     *
     * @see EntrySetExt
     */
    @NotNull
    EntrySetExt<MapExt.Entry<K, V>> entrySet();
}
