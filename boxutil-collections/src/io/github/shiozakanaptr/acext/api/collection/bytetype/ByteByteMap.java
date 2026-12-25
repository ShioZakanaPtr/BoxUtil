package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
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
public interface ByteByteMap extends MapExt<Byte, Byte>, ByteToByteFunction {
    default byte applyAs(byte key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(byte)
     */
    @Deprecated
    default Byte apply(Byte key) {
        return this.get(key);
    }

    byte get(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(byte)
     */
    @Deprecated
    default Byte get(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.get(((Byte) key).byteValue());
    }

    byte getOrDefault(byte key, byte defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(byte, byte)
     */
    @Deprecated
    default Byte getOrDefault(Object key, Byte defaultValue) {
        if (key == null || !(key instanceof Byte)) return defaultValue;
        return this.getOrDefault(((Byte) key).byteValue(), defaultValue.byteValue());
    }

    byte put(byte key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(byte, byte)
     */
    @Deprecated
    default Byte put(Byte key, Byte value) {
        return this.put(key.byteValue(), value.byteValue());
    }

    byte putIfAbsent(byte key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(byte, byte)
     */
    @Deprecated
    default Byte putIfAbsent(Byte key, Byte value) {
        return this.putIfAbsent(key.byteValue(), value.byteValue());
    }

    byte getAndAdd(byte key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(byte, byte)
     */
    @Deprecated
    default Byte getAndAdd(Byte key, Byte value) {
        return this.getAndAdd(key.byteValue(), value.byteValue());
    }

    byte remove(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte)
     */
    @Deprecated
    default Byte remove(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.remove(((Byte) key).byteValue());
    }

    boolean remove(byte key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte, byte)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Byte)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.remove(((Byte) key).byteValue(), ((Byte) value).byteValue());
    }

    byte replace(byte key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, byte)
     */
    @Deprecated
    default Byte replace(Byte key, Byte value) {
        if (key == null) return null;
        return this.replace(key.byteValue(), value.byteValue());
    }

    boolean replace(byte key, byte oldValue, byte newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, byte, byte)
     */
    @Deprecated
    default boolean replace(Byte key, Byte oldValue, Byte newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.byteValue(), oldValue.byteValue(), newValue.byteValue());
    }

    byte computeIfAbsent(byte key, @NotNull ByteFunction<? extends Byte> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(byte, ByteFunction)
     */
    @Deprecated
    default Byte computeIfAbsent(Byte key, @NotNull Function<? super Byte, ? extends Byte> mappingFunction) {
        return this.computeIfAbsent(key.byteValue(), (Byte l_t) -> mappingFunction.apply(l_t));
    }

    byte computeIfPresent(byte key, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(byte, ByteByteBiFunction)
     */
    @Deprecated
    default Byte computeIfPresent(Byte key, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte compute(byte key, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(byte, ByteByteBiFunction)
     */
    @Deprecated
    default Byte compute(Byte key, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return this.compute(key.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte merge(byte key, byte value, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(byte, byte, ByteByteBiFunction)
     */
    @Deprecated
    default Byte merge(Byte key, @NotNull Byte value, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return this.merge(key.byteValue(), value.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte update(byte key, @NotNull ByteUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(byte, ByteUnaryOperator)
     */
    @Deprecated
    default Byte update(Byte key, @NotNull Function<? super Byte, ? extends Byte> updateFunction) {
        return this.update(key.byteValue(), (byte l_t) -> updateFunction.apply(l_t).byteValue());
    }

    byte remapping(byte key, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction, ByteByteBiFunction<? extends Byte> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(byte, ByteByteBiFunction, ByteByteBiFunction)
     */
    @Deprecated
    default Byte remapping(Byte key, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u), (byte l_t, byte l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull ByteByteBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ByteByteBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Byte, ? super Byte> action) {
        this.forEach((byte l_t, byte l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ByteByteBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ByteByteBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> function) {
        this.replaceAll((byte l_t, byte l_u) -> function.apply(l_t, l_u).byteValue());
    }

    boolean removeIf(@NotNull ByteByteBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ByteByteBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Byte, ? super Byte> filter) {
        return this.removeIf((byte l_t, byte l_u) -> filter.test(l_t, l_u));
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
    ByteSet keySet();

    @NotNull
    ByteCollection values();

    @NotNull
    EntrySetExt<ByteByteMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Byte, Byte>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Byte, Byte> {
        byte getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Byte getKey() {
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
