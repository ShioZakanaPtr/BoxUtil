package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.bytetype.*;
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
public interface LongByteMap extends MapExt<Long, Byte>, LongToByteFunction {
    default byte applyAs(long key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Byte apply(Long key) {
        return this.get(key);
    }

    byte get(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long)
     */
    @Deprecated
    default Byte get(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.get(((Long) key).longValue());
    }

    byte getOrDefault(long key, byte defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, byte)
     */
    @Deprecated
    default Byte getOrDefault(Object key, Byte defaultValue) {
        if (key == null || !(key instanceof Long)) return defaultValue;
        return this.getOrDefault(((Long) key).longValue(), defaultValue.byteValue());
    }

    byte put(long key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, byte)
     */
    @Deprecated
    default Byte put(Long key, Byte value) {
        return this.put(key.longValue(), value.byteValue());
    }

    byte putIfAbsent(long key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, byte)
     */
    @Deprecated
    default Byte putIfAbsent(Long key, Byte value) {
        return this.putIfAbsent(key.longValue(), value.byteValue());
    }

    byte getAndAdd(long key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, byte)
     */
    @Deprecated
    default Byte getAndAdd(Long key, Byte value) {
        return this.getAndAdd(key.longValue(), value.byteValue());
    }

    byte remove(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long)
     */
    @Deprecated
    default Byte remove(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.remove(((Long) key).longValue());
    }

    boolean remove(long key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, byte)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Long)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.remove(((Long) key).longValue(), ((Byte) value).byteValue());
    }

    byte replace(long key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, byte)
     */
    @Deprecated
    default Byte replace(Long key, Byte value) {
        if (key == null) return null;
        return this.replace(key.longValue(), value.byteValue());
    }

    boolean replace(long key, byte oldValue, byte newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, byte, byte)
     */
    @Deprecated
    default boolean replace(Long key, Byte oldValue, Byte newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.longValue(), oldValue.byteValue(), newValue.byteValue());
    }

    byte computeIfAbsent(long key, @NotNull LongFunction<? extends Byte> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, LongFunction)
     */
    @Deprecated
    default Byte computeIfAbsent(Long key, @NotNull Function<? super Long, ? extends Byte> mappingFunction) {
        return this.computeIfAbsent(key.longValue(), (Long l_t) -> mappingFunction.apply(l_t));
    }

    byte computeIfPresent(long key, @NotNull LongByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, LongByteBiFunction)
     */
    @Deprecated
    default Byte computeIfPresent(Long key, @NotNull BiFunction<? super Long, ? super Byte, ? extends Byte> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.longValue(), (long l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte compute(long key, @NotNull LongByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, LongByteBiFunction)
     */
    @Deprecated
    default Byte compute(Long key, @NotNull BiFunction<? super Long, ? super Byte, ? extends Byte> remappingFunction) {
        return this.compute(key.longValue(), (long l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte merge(long key, byte value, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, byte, ByteByteBiFunction)
     */
    @Deprecated
    default Byte merge(Long key, @NotNull Byte value, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return this.merge(key.longValue(), value.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte update(long key, @NotNull ByteUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, ByteUnaryOperator)
     */
    @Deprecated
    default Byte update(Long key, @NotNull Function<? super Byte, ? extends Byte> updateFunction) {
        return this.update(key.longValue(), (byte l_t) -> updateFunction.apply(l_t).byteValue());
    }

    byte remapping(long key, @NotNull LongByteBiFunction<? extends Long> remappingFunction, ByteByteBiFunction<? extends Byte> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, LongByteBiFunction, ByteByteBiFunction)
     */
    @Deprecated
    default Byte remapping(Long key, @NotNull BiFunction<? super Long, ? super Byte, ? extends Long> remappingFunction, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.longValue(), (long l_t, byte l_u) -> remappingFunction.apply(l_t, l_u), (byte l_t, byte l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(long from, long to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(long, long)
     */
    @Deprecated
    default boolean swapAt(Long from, Long to) {
        return this.swapAt(from.longValue(), to.longValue());
    }

    boolean containsKey(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(long)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Long)) return false;
        return this.containsKey(((Long) key).longValue());
    }

    boolean containsValue(byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(byte)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Byte)) return false;
        return this.containsValue(((Byte) value).byteValue());
    }

    void forEach(@NotNull LongByteBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongByteBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Long, ? super Byte> action) {
        this.forEach((long l_t, byte l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull LongByteBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongByteBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Long, ? super Byte, ? extends Byte> function) {
        this.replaceAll((long l_t, byte l_u) -> function.apply(l_t, l_u).byteValue());
    }

    boolean removeIf(@NotNull LongByteBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongByteBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Long, ? super Byte> filter) {
        return this.removeIf((long l_t, byte l_u) -> filter.test(l_t, l_u));
    }

    byte getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Byte getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    byte setDefaultReturnValue(byte newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(byte)
     */
    @Deprecated
    default Byte setDefaultReturnValue(Byte newDefault) {
        return this.setDefaultReturnValue(newDefault.byteValue());
    }

    @NotNull
    LongSet keySet();

    @NotNull
    ByteCollection values();

    @NotNull
    EntrySetExt<LongByteMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Long, Byte>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Long, Byte> {
        long getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Long getKey() {
            return this.getKeyRaw();
        }

        byte getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Byte getValue() {
            return this.getValueRaw();
        }

        byte setValue(byte newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(byte)
         */
        @Deprecated
        default Byte setValue(Byte value) {
            return this.setValue(value.byteValue());
        }
    }

}
