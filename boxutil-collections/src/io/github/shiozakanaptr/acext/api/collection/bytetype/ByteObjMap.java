package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.util.function.bytetype.*;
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
public interface ByteObjMap<V> extends MapExt<Byte, V>, ByteFunction<V> {
    default V apply(byte key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #apply(byte)
     */
    @Deprecated
    default V apply(Byte key) {
        return this.get(key);
    }

    V get(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(byte)
     */
    @Deprecated
    default V get(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.get(((Byte) key).byteValue());
    }

    V getOrDefault(byte key, V defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(byte, V)
     */
    @Deprecated
    default V getOrDefault(Object key, V defaultValue) {
        if (key == null || !(key instanceof Byte)) return defaultValue;
        return this.getOrDefault(((Byte) key).byteValue(), defaultValue);
    }

    V put(byte key, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(byte, V)
     */
    @Deprecated
    default V put(Byte key, V value) {
        return this.put(key.byteValue(), value);
    }

    V putIfAbsent(byte key, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(byte, V)
     */
    @Deprecated
    default V putIfAbsent(Byte key, V value) {
        return this.putIfAbsent(key.byteValue(), value);
    }

    default V getAndAdd(byte key, V value) {
        return this.put(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(byte, V)
     */
    @Deprecated
    default V getAndAdd(Byte key, V value) {
        return this.getAndAdd(key.byteValue(), value);
    }

    V remove(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte)
     */
    @Deprecated
    default V remove(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.remove(((Byte) key).byteValue());
    }

    boolean remove(byte key, Object value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte, Object)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Byte)) return false;
        return this.remove(((Byte) key).byteValue(), value);
    }

    V replace(byte key, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, V)
     */
    @Deprecated
    default V replace(Byte key, V value) {
        if (key == null) return null;
        return this.replace(key.byteValue(), value);
    }

    boolean replace(byte key, V oldValue, V newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, V, V)
     */
    @Deprecated
    default boolean replace(Byte key, V oldValue, V newValue) {
        if (key == null) return false;
        return this.replace(key.byteValue(), oldValue, newValue);
    }

    V computeIfAbsent(byte key, @NotNull ByteFunction<? extends V> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(byte, ByteFunction)
     */
    @Deprecated
    default V computeIfAbsent(Byte key, @NotNull Function<? super Byte, ? extends V> mappingFunction) {
        return this.computeIfAbsent(key.byteValue(), (Byte l_t) -> mappingFunction.apply(l_t));
    }

    V computeIfPresent(byte key, @NotNull ByteObjBiFunction<? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(byte, ByteObjBiFunction)
     */
    @Deprecated
    default V computeIfPresent(Byte key, @NotNull BiFunction<? super Byte, ? super V, ? extends V> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.byteValue(), (byte l_t, V l_u) -> remappingFunction.apply(l_t, l_u));
    }

    V compute(byte key, @NotNull ByteObjBiFunction<? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(byte, ByteObjBiFunction)
     */
    @Deprecated
    default V compute(Byte key, @NotNull BiFunction<? super Byte, ? super V, ? extends V> remappingFunction) {
        return this.compute(key.byteValue(), (byte l_t, V l_u) -> remappingFunction.apply(l_t, l_u));
    }

    V merge(byte key, V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(byte, V, BiFunction)
     */
    @Deprecated
    default V merge(Byte key, @NotNull V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return this.merge(key.byteValue(), value, (V l_t, V l_u) -> remappingFunction.apply(l_t, l_u));
    }

    V update(byte key, @NotNull Function<? super V, ? extends V> updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(byte, Function)
     */
    @Deprecated
    default V update(Byte key, @NotNull Function<? super V, ? extends V> updateFunction) {
        return this.update(key.byteValue(), (V l_t) -> updateFunction.apply(l_t));
    }

    V remapping(byte key, @NotNull ByteObjBiFunction<? super V, ? extends Byte> remappingFunction, BiFunction<? super V, ? super V, ? extends V> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(byte, ByteObjBiFunction, BiFunction)
     */
    @Deprecated
    default V remapping(Byte key, @NotNull BiFunction<? super Byte, ? super V, ? extends Byte> remappingFunction, @NotNull BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.byteValue(), (byte l_t, V l_u) -> remappingFunction.apply(l_t, l_u), (V l_t, V l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(byte from, byte to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(byte, byte)
     */
    @Deprecated
    default boolean swapAt(Byte from, Byte to) {
        return this.swapAt(from.byteValue(), to.byteValue());
    }

    boolean containsKey(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(byte)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Byte)) return false;
        return this.containsKey(((Byte) key).byteValue());
    }

    void forEach(@NotNull ByteObjBiConsumer<? super V> action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ByteObjBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Byte, ? super V> action) {
        this.forEach((byte l_t, V l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ByteObjBiFunction<? super V, ? extends V> function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ByteObjBiFunction)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Byte, ? super V, ? extends V> function) {
        this.replaceAll((byte l_t, V l_u) -> function.apply(l_t, l_u));
    }

    boolean removeIf(@NotNull ByteObjBiPredicate<? super V> filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ByteObjBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Byte, ? super V> filter) {
        return this.removeIf((byte l_t, V l_u) -> filter.test(l_t, l_u));
    }

    @NotNull
    ByteSet keySet();

    @NotNull
    ObjCollection<V> values();

    @NotNull
    EntrySetExt<ByteObjMap.Entry<V>> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Byte, V>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry<V> extends MapExt.Entry<Byte, V> {
        byte getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Byte getKey() {
            return this.getKeyRaw();
        }
    }

}
