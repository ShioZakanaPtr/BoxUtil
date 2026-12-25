package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface IntByteMap extends MapExt<Integer, Byte>, IntToByteFunction {
    default byte applyAs(int key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Byte apply(Integer key) {
        return this.get(key);
    }

    byte get(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int)
     */
    @Deprecated
    default Byte get(Object key) {
        if (key == null || !(key instanceof Integer)) return null;
        return this.get(((Integer) key).intValue());
    }

    byte getOrDefault(int key, byte defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, byte)
     */
    @Deprecated
    default Byte getOrDefault(Object key, Byte defaultValue) {
        if (key == null || !(key instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) key).intValue(), defaultValue.byteValue());
    }

    byte put(int key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, byte)
     */
    @Deprecated
    default Byte put(Integer key, Byte value) {
        return this.put(key.intValue(), value.byteValue());
    }

    byte putIfAbsent(int key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, byte)
     */
    @Deprecated
    default Byte putIfAbsent(Integer key, Byte value) {
        return this.putIfAbsent(key.intValue(), value.byteValue());
    }

    byte getAndAdd(int key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, byte)
     */
    @Deprecated
    default Byte getAndAdd(Integer key, Byte value) {
        return this.getAndAdd(key.intValue(), value.byteValue());
    }

    byte remove(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int)
     */
    @Deprecated
    default Byte remove(Object key) {
        if (key == null || !(key instanceof Integer)) return null;
        return this.remove(((Integer) key).intValue());
    }

    boolean remove(int key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, byte)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Integer)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.remove(((Integer) key).intValue(), ((Byte) value).byteValue());
    }

    byte replace(int key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, byte)
     */
    @Deprecated
    default Byte replace(Integer key, Byte value) {
        if (key == null) return null;
        return this.replace(key.intValue(), value.byteValue());
    }

    boolean replace(int key, byte oldValue, byte newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, byte, byte)
     */
    @Deprecated
    default boolean replace(Integer key, Byte oldValue, Byte newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.intValue(), oldValue.byteValue(), newValue.byteValue());
    }

    byte computeIfAbsent(int key, @NotNull IntFunction<? extends Byte> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, IntFunction)
     */
    @Deprecated
    default Byte computeIfAbsent(Integer key, @NotNull Function<? super Integer, ? extends Byte> mappingFunction) {
        return this.computeIfAbsent(key.intValue(), (Integer l_t) -> mappingFunction.apply(l_t));
    }

    byte computeIfPresent(int key, @NotNull IntByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, IntByteBiFunction)
     */
    @Deprecated
    default Byte computeIfPresent(Integer key, @NotNull BiFunction<? super Integer, ? super Byte, ? extends Byte> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.intValue(), (int l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte compute(int key, @NotNull IntByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, IntByteBiFunction)
     */
    @Deprecated
    default Byte compute(Integer key, @NotNull BiFunction<? super Integer, ? super Byte, ? extends Byte> remappingFunction) {
        return this.compute(key.intValue(), (int l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte merge(int key, byte value, @NotNull ByteByteBiFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, byte, ByteByteBiFunction)
     */
    @Deprecated
    default Byte merge(Integer key, @NotNull Byte value, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> remappingFunction) {
        return this.merge(key.intValue(), value.byteValue(), (byte l_t, byte l_u) -> remappingFunction.apply(l_t, l_u));
    }

    byte update(int key, @NotNull ByteUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, ByteUnaryOperator)
     */
    @Deprecated
    default Byte update(Integer key, @NotNull Function<? super Byte, ? extends Byte> updateFunction) {
        return this.update(key.intValue(), (byte l_t) -> updateFunction.apply(l_t).byteValue());
    }

    byte remapping(int key, @NotNull IntByteBiFunction<? extends Integer> remappingFunction, ByteByteBiFunction<? extends Byte> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, IntByteBiFunction, ByteByteBiFunction)
     */
    @Deprecated
    default Byte remapping(Integer key, @NotNull BiFunction<? super Integer, ? super Byte, ? extends Integer> remappingFunction, @NotNull BiFunction<? super Byte, ? super Byte, ? extends Byte> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.intValue(), (int l_t, byte l_u) -> remappingFunction.apply(l_t, l_u), (byte l_t, byte l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(int from, int to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(int, int)
     */
    @Deprecated
    default boolean swapAt(Integer from, Integer to) {
        return this.swapAt(from.intValue(), to.intValue());
    }

    boolean containsKey(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(int)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Integer)) return false;
        return this.containsKey(((Integer) key).intValue());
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

    void forEach(@NotNull IntByteBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntByteBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Integer, ? super Byte> action) {
        this.forEach((int l_t, byte l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull IntByteBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntByteBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Integer, ? super Byte, ? extends Byte> function) {
        this.replaceAll((int l_t, byte l_u) -> function.apply(l_t, l_u).byteValue());
    }

    boolean removeIf(@NotNull IntByteBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntByteBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Integer, ? super Byte> filter) {
        return this.removeIf((int l_t, byte l_u) -> filter.test(l_t, l_u));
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
    IntSet keySet();

    @NotNull
    ByteCollection values();

    @NotNull
    EntrySetExt<IntByteMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Integer, Byte>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Integer, Byte> {
        int getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Integer getKey() {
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
