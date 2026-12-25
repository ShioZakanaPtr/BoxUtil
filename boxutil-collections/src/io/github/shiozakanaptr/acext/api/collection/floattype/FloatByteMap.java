package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteCollection;
import io.github.shiozakanaptr.acext.util.function.floattype.*;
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
public interface FloatByteMap extends MapExt<Float, Byte>, FloatToByteFunction {
    default byte applyAs(float key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(float)
     */
    @Deprecated
    default Byte apply(Float key) {
        return this.get(key);
    }

    byte get(float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(float)
     */
    @Deprecated
    default Byte get(Object key) {
        if (key == null || !(key instanceof Float)) return null;
        return this.get(((Float) key).floatValue());
    }

    byte getOrDefault(float key, byte defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(float, byte)
     */
    @Deprecated
    default Byte getOrDefault(Object key, Byte defaultValue) {
        if (key == null || !(key instanceof Float)) return defaultValue;
        return this.getOrDefault(((Float) key).floatValue(), defaultValue.byteValue());
    }

    byte put(float key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(float, byte)
     */
    @Deprecated
    default Byte put(Float key, Byte value) {
        return this.put(key.floatValue(), value.byteValue());
    }

    byte putIfAbsent(float key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(float, byte)
     */
    @Deprecated
    default Byte putIfAbsent(Float key, Byte value) {
        return this.putIfAbsent(key.floatValue(), value.byteValue());
    }

    byte getAndAdd(float key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(float, byte)
     */
    @Deprecated
    default Byte getAndAdd(Float key, Byte value) {
        return this.getAndAdd(key.floatValue(), value.byteValue());
    }

    byte remove(float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float)
     */
    @Deprecated
    default Byte remove(Object key) {
        if (key == null || !(key instanceof Float)) return null;
        return this.remove(((Float) key).floatValue());
    }

    boolean remove(float key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float, byte)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Float)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.remove(((Float) key).floatValue(), ((Byte) value).byteValue());
    }

    byte replace(float key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, byte)
     */
    @Deprecated
    default Byte replace(Float key, Byte value) {
        if (key == null) return null;
        return this.replace(key.floatValue(), value.byteValue());
    }

    boolean replace(float key, byte oldValue, byte newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, byte, byte)
     */
    @Deprecated
    default boolean replace(Float key, Byte oldValue, Byte newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.floatValue(), oldValue.byteValue(), newValue.byteValue());
    }

    byte computeIfAbsent(float key, @NotNull FloatFunction<? extends Byte> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(float, FloatFunction)
     */
    @Deprecated
    default Byte computeIfAbsent(Float key, @NotNull Function<? super Float, ? extends Byte> mappingFunction) {
        return this.computeIfAbsent(key.floatValue(), (Float l_t) -> mappingFunction.apply(l_t));
    }

    byte computeIfPresent(float key, @NotNull FloatByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(float, FloatByteBiFunction)
     */
    @Deprecated
    default Byte computeIfPresent(Float key, @NotNull BiFunction<? super Float, ? super Byte, ? extends Byte> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.floatValue(), (float l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte compute(float key, @NotNull FloatByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(float, FloatByteBiFunction)
     */
    @Deprecated
    default Byte compute(Float key, @NotNull BiFunction<? super Float, ? super Byte, ? extends Byte> remappingFunction) {
        return this.compute(key.floatValue(), (float l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte merge(float key, byte value, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(float, byte, ByteByteBiFunction)
     */
    @Deprecated
    default Byte merge(Float key, @NotNull Byte value, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return this.merge(key.floatValue(), value.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte update(float key, @NotNull ByteUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(float, ByteUnaryOperator)
     */
    @Deprecated
    default Byte update(Float key, @NotNull Function<? super Byte, ? extends Byte> updateFunction) {
        return this.update(key.floatValue(), (byte l_t) -> updateFunction.apply(l_t).byteValue());
    }

    byte remapping(float key, @NotNull FloatByteBiFunction<? extends Float> remappingFunction, ByteByteBiFunction<? extends Byte> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(float, FloatByteBiFunction, ByteByteBiFunction)
     */
    @Deprecated
    default Byte remapping(Float key, @NotNull BiFunction<? super Float, ? super Byte, ? extends Float> remappingFunction, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.floatValue(), (float l_t, byte l_u) -> remappingFunction.apply(l_t, l_u), (byte l_t, byte l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(float from, float to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(float, float)
     */
    @Deprecated
    default boolean swapAt(Float from, Float to) {
        return this.swapAt(from.floatValue(), to.floatValue());
    }

    boolean containsKey(float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(float)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Float)) return false;
        return this.containsKey(((Float) key).floatValue());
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

    void forEach(@NotNull FloatByteBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(FloatByteBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Float, ? super Byte> action) {
        this.forEach((float l_t, byte l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull FloatByteBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(FloatByteBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Float, ? super Byte, ? extends Byte> function) {
        this.replaceAll((float l_t, byte l_u) -> function.apply(l_t, l_u).byteValue());
    }

    boolean removeIf(@NotNull FloatByteBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(FloatByteBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Float, ? super Byte> filter) {
        return this.removeIf((float l_t, byte l_u) -> filter.test(l_t, l_u));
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
    FloatSet keySet();

    @NotNull
    ByteCollection values();

    @NotNull
    EntrySetExt<FloatByteMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Float, Byte>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Float, Byte> {
        float getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Float getKey() {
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
