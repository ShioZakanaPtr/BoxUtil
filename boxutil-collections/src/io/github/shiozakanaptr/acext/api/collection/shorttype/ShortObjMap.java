package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
import io.github.shiozakanaptr.acext.util.function.objecttype.*;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.BiFunction;

/**
 * Type specialization interface.
 *
 * @see MapExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface ShortObjMap<V> extends MapExt<Short, V>, ShortFunction<V> {
    default V apply(short key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(short)
     */
    @Deprecated
    default V apply(Short key) {
        return this.get(key);
    }

    V get(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(short)
     */
    @Deprecated
    default V get(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.get(((Short) key).shortValue());
    }

    V getOrDefault(short key, V defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(short, V)
     */
    @Deprecated
    default V getOrDefault(Object key, V defaultValue) {
        if (key == null || !(key instanceof Short)) return defaultValue;
        return this.getOrDefault(((Short) key).shortValue(), defaultValue);
    }

    V put(short key, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, V)
     */
    @Deprecated
    default V put(Short key, V value) {
        return this.put(key.shortValue(), value);
    }

    V putIfAbsent(short key, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(short, V)
     */
    @Deprecated
    default V putIfAbsent(Short key, V value) {
        return this.putIfAbsent(key.shortValue(), value);
    }

    default V getAndAdd(short key, V value) {
        return this.put(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(short, V)
     */
    @Deprecated
    default V getAndAdd(Short key, V value) {
        return this.getAndAdd(key.shortValue(), value);
    }

    V remove(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short)
     */
    @Deprecated
    default V remove(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.remove(((Short) key).shortValue());
    }

    boolean remove(short key, Object value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short, Object)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Short)) return false;
        return this.remove(((Short) key).shortValue(), value);
    }

    V replace(short key, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, V)
     */
    @Deprecated
    default V replace(Short key, V value) {
        if (key == null) return null;
        return this.replace(key.shortValue(), value);
    }

    boolean replace(short key, V oldValue, V newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, V, V)
     */
    @Deprecated
    default boolean replace(Short key, V oldValue, V newValue) {
        if (key == null) return false;
        return this.replace(key.shortValue(), oldValue, newValue);
    }

    V computeIfAbsent(short key, @NotNull ShortFunction<? extends V> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(short, ShortFunction)
     */
    @Deprecated
    default V computeIfAbsent(Short key, @NotNull Function<? super Short, ? extends V> mappingFunction) {
        return this.computeIfAbsent(key.shortValue(), (Short l_t) -> mappingFunction.apply(l_t));
    }

    V computeIfPresent(short key, @NotNull ShortObjBiFunction<? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(short, ShortObjBiFunction)
     */
    @Deprecated
    default V computeIfPresent(Short key, @NotNull BiFunction<? super Short, ? super V, ? extends V> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.shortValue(), (short l_t, V l_u) -> remappingFunction.apply(l_t, l_u));
    }

    V compute(short key, @NotNull ShortObjBiFunction<? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(short, ShortObjBiFunction)
     */
    @Deprecated
    default V compute(Short key, @NotNull BiFunction<? super Short, ? super V, ? extends V> remappingFunction) {
        return this.compute(key.shortValue(), (short l_t, V l_u) -> remappingFunction.apply(l_t, l_u));
    }

    V merge(short key, V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(short, V, BiFunction)
     */
    @Deprecated
    default V merge(Short key, @NotNull V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return this.merge(key.shortValue(), value, (V l_t, V l_u) -> remappingFunction.apply(l_t, l_u));
    }

    V update(short key, @NotNull Function<? super V, ? extends V> updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(short, Function)
     */
    @Deprecated
    default V update(Short key, @NotNull Function<? super V, ? extends V> updateFunction) {
        return this.update(key.shortValue(), (V l_t) -> updateFunction.apply(l_t));
    }

    V remapping(short key, @NotNull ShortObjBiFunction<? super V, ? extends Short> remappingFunction, BiFunction<? super V, ? super V, ? extends V> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortObjBiFunction, BiFunction)
     */
    @Deprecated
    default V remapping(Short key, @NotNull BiFunction<? super Short, ? super V, ? extends Short> remappingFunction, @NotNull BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.shortValue(), (short l_t, V l_u) -> remappingFunction.apply(l_t, l_u), (V l_t, V l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(short from, short to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(short, short)
     */
    @Deprecated
    default boolean swapAt(Short from, Short to) {
        return this.swapAt(from.shortValue(), to.shortValue());
    }

    boolean containsKey(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(short)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Short)) return false;
        return this.containsKey(((Short) key).shortValue());
    }

    void forEach(@NotNull ShortObjBiConsumer<? super V> action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ShortObjBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Short, ? super V> action) {
        this.forEach((short l_t, V l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ShortObjBiFunction<? super V, ? extends V> function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ShortObjBiFunction)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Short, ? super V, ? extends V> function) {
        this.replaceAll((short l_t, V l_u) -> function.apply(l_t, l_u));
    }

    boolean removeIf(@NotNull ShortObjBiPredicate<? super V> filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ShortObjBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Short, ? super V> filter) {
        return this.removeIf((short l_t, V l_u) -> filter.test(l_t, l_u));
    }

    @NotNull
    ShortSet keySet();

    @NotNull
    ObjCollection<V> values();

    @NotNull
    EntrySetExt<ShortObjMap.Entry<V>> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Short, V>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry<V> extends MapExt.Entry<Short, V> {
        short getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Short getKey() {
            return this.getKeyRaw();
        }
    }

}
