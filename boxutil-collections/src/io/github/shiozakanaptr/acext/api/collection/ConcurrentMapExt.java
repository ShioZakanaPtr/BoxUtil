package io.github.shiozakanaptr.acext.api.collection;

import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * A concurrent {@link MapExt} that combines the additional mapping operations
 * of {@link MapExt} with the thread-safety and atomicity contract of
 * {@link ConcurrentMap}.
 *
 * <p>As a matter of principle, this interface does not introduce or define any
 * additional methods or members of its own. Its sole purpose is to extend both
 * {@link MapExt} and {@link ConcurrentMap}, thereby providing concurrency
 * guarantees for the additional methods inherited from {@link MapExt}.
 *
 * <p>In addition to the operations inherited from {@link MapExt} and
 * {@link ConcurrentMap}, a {@code ConcurrentMapExt} exposes the extra map
 * operations in a form suitable for concurrent use. Unless a concrete
 * implementation documents otherwise, operations that update a mapping should
 * preserve the atomicity guarantees required by {@link ConcurrentMap}; the
 * exact atomicity and consistency guarantees of the additional operations are
 * defined by the concrete implementation.
 *
 * <p>The views and iterators exposed through the {@link java.util.Map} contract
 * are expected to follow the weakly consistent semantics of {@link ConcurrentMap}
 * unless an implementation documents stronger guarantees.
 *
 * <p><b>Null handling:</b> Typically, when a key or value is of a specific
 * primitive type defined by the implementation, {@code null} cannot be
 * represented. In that case the strict bit pattern of the integral value
 * {@code 0} and of the floating-point value {@code +0.0} is used to represent
 * {@code null}, as the annotation
 * {@link io.github.shiozakanaptr.acext.annotation.NotBinaryZero} shown. All
 * other values remain ordinary non-null values. Concrete implementations of
 * {@link ConcurrentMap} may impose additional restrictions on {@code null}
 * keys and values; consult their documentation.
 *
 * <p><b>Optional operations:</b> Implementations may not support every
 * mutating operation. An implementation that does not support a mutating
 * operation is documented as throwing {@link UnsupportedOperationException}
 * for that operation. Callers should consult the documentation of the concrete
 * implementation for the operations it supports and their concurrency
 * semantics.
 *
 * <p><b>Thread-safe:</b> This interface is intended for concurrent use.
 * Concrete implementations define their exact thread-safety, atomicity and
 * consistency guarantees.
 *
 * <p><b>Concurrent support for additional {@link MapExt} operations:</b>
 * The following additional operations inherited from {@link MapExt} are
 * supported with concurrent semantics by this interface:
 *
 * <ul>
 *   <li>{@link MapExt#getAndAdd}</li>
 *   <li>{@link MapExt#update}</li>
 *   <li>{@link MapExt#remapping}</li>
 *   <li>{@link MapExt#swapAt}</li>
 * </ul>
 *
 * <p>For any additional {@link MapExt} operations not listed above, no
 * concurrent semantics are guaranteed unless the concrete implementation
 * explicitly documents them. Callers should consult the documentation of the
 * concrete implementation to confirm the thread-safety, atomicity and
 * consistency guarantees of each additional method.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values
 *
 * @see MapExt
 * @see ConcurrentMap
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface ConcurrentMapExt<K, V> extends MapExt<K, V>, ConcurrentMap<K, V> {
    /**
     * Atomically updates the mapping for the given key using the specified
     * {@code delta} and returns the previous value, or
     * {@link #getDefaultReturnValue()} if the key had no mapping before this call.
     * When the value type is a primitive type specialized by the implementation,
     * {@code delta} is added to the current value. The read, addition, and write
     * are performed as a single atomic action, so no other thread can observe an
     * intermediate state or modify the mapping concurrently.
     *
     * <p>For reference value types, this default implementation cannot perform
     * arithmetic addition. It exists so that the method can be invoked on any
     * {@code ConcurrentMapExt}, and it atomically stores {@code delta} as the new
     * value for the key while returning the previous value, or the default return
     * value when the key was absent. This implementation assumes that neither keys
     * nor values are {@code null}, so a {@code null} old value observed by the
     * compute function unambiguously means the key is absent.
     *
     * <p><b>Implementation requirements:</b> When the value type is a primitive
     * type specialized by an implementation, that implementation must provide a
     * type-specific {@code getAndAdd} method that performs atomic arithmetic
     * addition, and must also override this method so that calls through the
     * generic entry point perform the same atomic addition. For a
     * {@code Long}-valued specialization, the default form is:
     *
     * <pre> {@code
     * default Long getAndAdd(K key, Long delta) {
     *     Objects.requireNonNull(delta);
     *     return this.compute(key, (k, oldValue) ->
     *             oldValue == null ? this.getDefaultReturnValue() + delta : oldValue + delta);
     * }
     * }</pre>
     *
     * @implSpec
     * The default implementation delegates to
     * {@link ConcurrentMap#put(Object, Object)}:
     *
     * <pre> {@code
     * return put(key, delta);
     * }</pre>
     *
     * @param key key with which the specified value is to be associated
     * @param delta the value to be added to the current mapped value
     * @return the value previously associated with {@code key}, or
     *         {@link #getDefaultReturnValue()} if {@code key} had no mapping
     * @throws ClassCastException if {@code key} cannot be cast to {@code K}
     * @throws NullPointerException if {@code delta} is {@code null}, or if
     *         {@code key} is {@code null} and this map does not permit null keys
     * @throws UnsupportedOperationException if the {@code compute} operation is not
     *         supported by this map
     */
    default V getAndAdd(K key, V delta) {
        Objects.requireNonNull(delta);
        return this.put(key, delta);
    }

    /**
     * Updates the mapping for the specified key using the given update function.
     * If the specified key is not already associated with a value, the update
     * function is applied to {@link #getDefaultReturnValue()}; otherwise, it is
     * applied to the current value. The resulting value is then associated with
     * the specified key.
     *
     * <p>This method is atomic. The update function is applied and the mapping is
     * written within a single atomic action, so no other thread can observe an
     * intermediate state or modify the mapping concurrently. If the update
     * function throws an (unchecked) exception, the exception is rethrown and the
     * mapping is left unchanged. The update function should not modify this map
     * during computation.
     *
     * @implSpec
     * The default implementation delegates to
     * {@link java.util.concurrent.ConcurrentMap#compute(Object, java.util.function.BiFunction)}.
     * When the key is absent, {@code compute} supplies {@code null} as the old
     * value, which is replaced by {@link #getDefaultReturnValue()} before the
     * update function is applied:
     *
     * <pre> {@code
     * return compute(key, (k, oldValue) ->
     *     updateFunction.apply(oldValue == null ? getDefaultReturnValue() : oldValue));
     * }</pre>
     *
     * <p>This implementation assumes neither keys nor values are {@code null}, so
     * a {@code null} old value unambiguously means the key is absent.
     *
     * @param key key whose mapping is to be updated
     * @param updateFunction the function to compute a new value from the current
     *        value, or from {@link #getDefaultReturnValue()} if the key is absent
     * @return the new value associated with the specified key
     * @throws NullPointerException if {@code updateFunction} is {@code null}
     * @throws UnsupportedOperationException if the {@code compute} operation is not
     *         supported by this map
     */
    default V update(K key, @NotNull Function<? super V, ? extends V> updateFunction) {
        Objects.requireNonNull(updateFunction);
        return this.compute(key, (k, oldValue) ->
                updateFunction.apply(oldValue == null ? this.getDefaultReturnValue() : oldValue));
    }

    /**
     * Remaps the mapping for the specified key. If the specified key is not
     * already associated with a value, returns the default return value.
     * Otherwise, computes a new key from the specified key and its current value
     * using the given remapping function, and associates the current value with
     * the new key, merging with any existing value at the new key when necessary.
     *
     * <p>The removal of the old key mapping and the insertion of the new key
     * mapping are two separate atomic operations. Each is performed with a
     * conditional {@link java.util.concurrent.ConcurrentMap} operation, so a
     * concurrent change to the involved mappings is detected. The two operations
     * are not atomic as a whole, so other threads may observe the state between
     * them. If either function throws an (unchecked) exception, the exception is
     * rethrown.
     *
     * @implSpec
     * The default implementation reads the current value with {@code get(key)} and
     * returns the default return value when it is {@code null}, since this map does
     * not permit {@code null} values. When the remapping function returns a
     * different key or {@code null}, the old mapping is removed with
     * {@code remove(key, currValue)}, which succeeds only if the mapping still
     * holds the value that was tested. The new mapping is written with
     * {@code put(newKey, currValue)}. If the new key already has a value, the merge
     * function is applied and the result is written with {@code put(newKey, newValue)};
     * a {@code null} merge result removes the new key with
     * {@code remove(newKey, oldValue)} and returns the default return value.
     *
     * <pre> {@code
     * V def = getDefaultReturnValue();
     * V currValue = get(key);
     * if (currValue == null) return def;
     *
     * K newKey = remappingFunction.apply(key, currValue);
     * if (newKey == null || !Objects.equals(newKey, key))
     *     remove(key, currValue);
     * if (newKey == null) return def;
     * if (!Objects.equals(newKey, key)) {
     *     V oldValue = get(newKey);
     *     if (oldValue == null) {
     *         put(newKey, currValue);
     *     } else {
     *         V newValue = mergeFunction.apply(oldValue, currValue);
     *         if (newValue == null) {
     *             remove(newKey, oldValue);
     *             return def;
     *         }
     *         put(newKey, newValue);
     *         currValue = newValue;
     *     }
     * }
     * return currValue;
     * }</pre>
     *
     * @param key key whose mapping is to be remapped
     * @param remappingFunction the function to compute a new key from the
     *        specified key and its current value
     * @param mergeFunction the function to merge an existing value at the new key
     *        with the current value
     * @return the resulting value for the specified key, or the default return
     *         value if the key is absent, the remapping function returns
     *         {@code null}, or the merge function returns {@code null}
     * @throws NullPointerException if {@code remappingFunction} or
     *         {@code mergeFunction} is {@code null}
     * @throws UnsupportedOperationException if {@code put} or {@code remove} is not
     *         supported by this map
     */
    default V remapping(K key, @NotNull BiFunction<? super K, ? super V, ? extends K> remappingFunction, @NotNull BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        Objects.requireNonNull(remappingFunction);
        Objects.requireNonNull(mergeFunction);

        V def = this.getDefaultReturnValue();
        V currValue = this.get(key);
        if (currValue == null) return def;

        K newKey = remappingFunction.apply(key, currValue);

        if (newKey == null || !Objects.equals(newKey, key)) this.remove(key, currValue);
        if (newKey == null) return def;
        if (!Objects.equals(newKey, key)) {
            V oldValue = this.get(newKey);
            if (oldValue == null) {
                this.put(newKey, currValue);
            } else {
                V newValue = mergeFunction.apply(oldValue, currValue);
                if (newValue == null) {
                    this.remove(newKey, oldValue);
                    return def;
                }
                this.put(newKey, newValue);
                currValue = newValue;
            }
        }
        return currValue;
    }

    /**
     * Swaps the values associated with the specified keys. If both keys are
     * present, the value associated with {@code from} is associated with
     * {@code to}, and the value associated with {@code to} is associated with
     * {@code from}; then {@code true} is returned. If either key is not present,
     * this map is left unchanged and {@code false} is returned. If {@code from}
     * and {@code to} are equal, this operation has no effect and returns
     * {@code true} if that key is present, {@code false} otherwise.
     *
     * <p>This method is atomic. The exchange is performed with conditional
     * {@link java.util.concurrent.ConcurrentMap} operations so that no other thread
     * can observe an intermediate state in which only one of the two mappings has
     * been updated. Under continuous concurrent modification of either mapping,
     * the retry loop may be repeated indefinitely.
     *
     * @implSpec
     * The default implementation uses a compare-and-set loop. It reads both values,
     * then attempts {@code replace(from, left, right)} followed by
     * {@code replace(to, right, left)}. If the second replacement fails because the
     * mapping changed, the first replacement is rolled back with
     * {@code replace(from, right, left)} and the loop restarts. A {@code null} value
     * denotes an absent key, which is valid because this map does not permit
     * {@code null} values.
     *
     * <pre> {@code
     * if (from.equals(to)) return containsKey(from);
     * while (true) {
     *     V left = get(from);
     *     V right = get(to);
     *     if (left == null || right == null) return false;
     *     if (!replace(from, left, right)) continue;
     *     if (!replace(to, right, left)) {
     *         replace(from, right, left);
     *         continue;
     *     }
     *     return true;
     * }
     * }</pre>
     *
     * @param from the key whose value is to be exchanged with the value of
     *        {@code to}
     * @param to the key whose value is to be exchanged with the value of
     *        {@code from}
     * @return {@code true} if both keys were present and their values were
     *         exchanged, or if {@code from} equals {@code to} and that key is
     *         present; {@code false} otherwise
     * @throws NullPointerException if {@code from} or {@code to} is {@code null}
     * @throws UnsupportedOperationException if {@code replace} is not supported by
     *         this map and both keys are present
     */
    default boolean swapAt(K from, K to) {
        Objects.requireNonNull(from);
        Objects.requireNonNull(to);
        if (from.equals(to)) return this.containsKey(from);

        while (true) {
            V left = this.get(from);
            V right = this.get(to);
            if (left == null || right == null) return false;
            if (!this.replace(from, left, right)) continue;
            if (!this.replace(to, right, left)) {
                this.replace(from, right, left);
                continue;
            }
            return true;
        }
    }

    /**
     * Removes all the mappings from this map for which the given filter
     * returns {@code true}. This method returns {@code true} if at least one
     * mapping was removed, and {@code false} otherwise.
     *
     * <p>Removal is performed with {@link #remove(Object, Object)}, so a mapping
     * is deleted only if it is still present and still associated with the value
     * currently being tested. If the value changes concurrently after the filter
     * has accepted it, the mapping is re-read and tested again; the filter may
     * therefore be invoked more than once for the same key. Processing stops when
     * the filter rejects the current value, the removal succeeds, or the key is
     * no longer present in this map.
     *
     * <p>The entries are traversed through {@link #entrySet()}. As with other
     * traversals of this map, the iteration is weakly consistent: mappings added
     * or removed concurrently with this operation may or may not be observed, and
     * no {@link java.util.ConcurrentModificationException} is thrown because of
     * such concurrent modification. Errors or runtime exceptions thrown by the
     * filter are relayed to the caller. An entry that has left the map before its
     * key and value are read is skipped.
     *
     * @implSpec
     * This implementation iterates over {@link #entrySet()}. For each entry it
     * reads the key and value inside a {@code try} block; if {@code getKey()} or
     * {@code getValue()} throws an {@link IllegalStateException}, the entry is
     * treated as no longer present and is skipped. While
     * {@code filter.test(key, value)} returns {@code true}, it attempts
     * {@code remove(key, value)}. A successful removal sets a flag that is
     * returned on completion and breaks the loop. If the removal fails because
     * the mapping changed, it re-reads the current value with {@code get(key)}
     * and retries; the loop ends when {@code get(key)} returns {@code null}, which
     * is taken to mean that the key is no longer mapped. This assumes this map
     * does not permit {@code null} values. Under continuous concurrent
     * modification of the same mapping, the retry loop may be repeated
     * indefinitely.
     *
     * @param filter a predicate which returns {@code true} for mappings to be
     *               removed
     * @return {@code true} if at least one mapping was removed, {@code false}
     *         otherwise
     * @throws NullPointerException if the specified filter is {@code null}
     * @throws UnsupportedOperationException if the {@code remove(Object, Object)}
     *         operation is not supported by this map
     */
    default boolean removeIf(@NotNull BiPredicate<? super K, ? super V> filter) {
        boolean result = false;
        for (Map.Entry<K, V> entry : this.entrySet()) {
            K key;
            V value;
            try {
                key = entry.getKey();
                value = entry.getValue();
            } catch(IllegalStateException ise) {
                // this usually means the entry is no longer in the map.
                continue;
            }
            while (filter.test(key, value)) {
                if (this.remove(key, value)) {
                    // removed
                    result = true;
                    break;
                }
                // value changed or key is gone
                if ((value = this.get(key)) == null) {
                    // key is no longer in the map.
                    break;
                }
            }
        }
        return result;
    }
}
