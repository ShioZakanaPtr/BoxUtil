package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteCollection;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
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
public interface ShortByteMap extends MapExt<Short, Byte>, ShortToByteFunction {
    default byte applyAs(short key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(short)
     */
    @Deprecated
    default Byte apply(Short key) {
        return this.get(key);
    }

    byte get(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(short)
     */
    @Deprecated
    default Byte get(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.get(((Short) key).shortValue());
    }

    byte getOrDefault(short key, byte defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(short, byte)
     */
    @Deprecated
    default Byte getOrDefault(Object key, Byte defaultValue) {
        if (key == null || !(key instanceof Short)) return defaultValue;
        return this.getOrDefault(((Short) key).shortValue(), defaultValue.byteValue());
    }

    byte put(short key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, byte)
     */
    @Deprecated
    default Byte put(Short key, Byte value) {
        return this.put(key.shortValue(), value.byteValue());
    }

    byte putIfAbsent(short key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(short, byte)
     */
    @Deprecated
    default Byte putIfAbsent(Short key, Byte value) {
        return this.putIfAbsent(key.shortValue(), value.byteValue());
    }

    byte getAndAdd(short key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(short, byte)
     */
    @Deprecated
    default Byte getAndAdd(Short key, Byte value) {
        return this.getAndAdd(key.shortValue(), value.byteValue());
    }

    byte remove(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short)
     */
    @Deprecated
    default Byte remove(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.remove(((Short) key).shortValue());
    }

    boolean remove(short key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short, byte)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Short)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.remove(((Short) key).shortValue(), ((Byte) value).byteValue());
    }

    byte replace(short key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, byte)
     */
    @Deprecated
    default Byte replace(Short key, Byte value) {
        if (key == null) return null;
        return this.replace(key.shortValue(), value.byteValue());
    }

    boolean replace(short key, byte oldValue, byte newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, byte, byte)
     */
    @Deprecated
    default boolean replace(Short key, Byte oldValue, Byte newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.shortValue(), oldValue.byteValue(), newValue.byteValue());
    }

    byte computeIfAbsent(short key, @NotNull ShortFunction<? extends Byte> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(short, ShortFunction)
     */
    @Deprecated
    default Byte computeIfAbsent(Short key, @NotNull Function<? super Short, ? extends Byte> mappingFunction) {
        return this.computeIfAbsent(key.shortValue(), (Short l_t) -> mappingFunction.apply(l_t));
    }

    byte computeIfPresent(short key, @NotNull ShortByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(short, ShortByteBiFunction)
     */
    @Deprecated
    default Byte computeIfPresent(Short key, @NotNull BiFunction<? super Short, ? super Byte, ? extends Byte> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.shortValue(), (short l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte compute(short key, @NotNull ShortByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(short, ShortByteBiFunction)
     */
    @Deprecated
    default Byte compute(Short key, @NotNull BiFunction<? super Short, ? super Byte, ? extends Byte> remappingFunction) {
        return this.compute(key.shortValue(), (short l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte merge(short key, byte value, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(short, byte, ByteByteBiFunction)
     */
    @Deprecated
    default Byte merge(Short key, @NotNull Byte value, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return this.merge(key.shortValue(), value.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte update(short key, @NotNull ByteUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(short, ByteUnaryOperator)
     */
    @Deprecated
    default Byte update(Short key, @NotNull Function<? super Byte, ? extends Byte> updateFunction) {
        return this.update(key.shortValue(), (byte l_t) -> updateFunction.apply(l_t).byteValue());
    }

    byte remapping(short key, @NotNull ShortByteBiFunction<? extends Short> remappingFunction, ByteByteBiFunction<? extends Byte> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortByteBiFunction, ByteByteBiFunction)
     */
    @Deprecated
    default Byte remapping(Short key, @NotNull BiFunction<? super Short, ? super Byte, ? extends Short> remappingFunction, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.shortValue(), (short l_t, byte l_u) -> remappingFunction.apply(l_t, l_u), (byte l_t, byte l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull ShortByteBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ShortByteBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Short, ? super Byte> action) {
        this.forEach((short l_t, byte l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ShortByteBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ShortByteBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Short, ? super Byte, ? extends Byte> function) {
        this.replaceAll((short l_t, byte l_u) -> function.apply(l_t, l_u).byteValue());
    }

    boolean removeIf(@NotNull ShortByteBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ShortByteBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Short, ? super Byte> filter) {
        return this.removeIf((short l_t, byte l_u) -> filter.test(l_t, l_u));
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
    ShortSet keySet();

    @NotNull
    ByteCollection values();

    @NotNull
    EntrySetExt<ShortByteMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Short, Byte>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Short, Byte> {
        short getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Short getKey() {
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
