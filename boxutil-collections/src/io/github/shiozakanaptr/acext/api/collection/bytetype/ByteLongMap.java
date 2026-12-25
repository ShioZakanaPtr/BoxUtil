package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.util.function.bytetype.*;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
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
public interface ByteLongMap extends MapExt<Byte, Long>, ByteToLongFunction {
    default long applyAs(byte key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(byte)
     */
    @Deprecated
    default Long apply(Byte key) {
        return this.get(key);
    }

    long get(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(byte)
     */
    @Deprecated
    default Long get(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.get(((Byte) key).byteValue());
    }

    long getOrDefault(byte key, long defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(byte, long)
     */
    @Deprecated
    default Long getOrDefault(Object key, Long defaultValue) {
        if (key == null || !(key instanceof Byte)) return defaultValue;
        return this.getOrDefault(((Byte) key).byteValue(), defaultValue.longValue());
    }

    long put(byte key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(byte, long)
     */
    @Deprecated
    default Long put(Byte key, Long value) {
        return this.put(key.byteValue(), value.longValue());
    }

    long putIfAbsent(byte key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(byte, long)
     */
    @Deprecated
    default Long putIfAbsent(Byte key, Long value) {
        return this.putIfAbsent(key.byteValue(), value.longValue());
    }

    long getAndAdd(byte key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(byte, long)
     */
    @Deprecated
    default Long getAndAdd(Byte key, Long value) {
        return this.getAndAdd(key.byteValue(), value.longValue());
    }

    long remove(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte)
     */
    @Deprecated
    default Long remove(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.remove(((Byte) key).byteValue());
    }

    boolean remove(byte key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte, long)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Byte)) return false;
        if (value == null || !(value instanceof Long)) return false;
        return this.remove(((Byte) key).byteValue(), ((Long) value).longValue());
    }

    long replace(byte key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, long)
     */
    @Deprecated
    default Long replace(Byte key, Long value) {
        if (key == null) return null;
        return this.replace(key.byteValue(), value.longValue());
    }

    boolean replace(byte key, long oldValue, long newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, long, long)
     */
    @Deprecated
    default boolean replace(Byte key, Long oldValue, Long newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.byteValue(), oldValue.longValue(), newValue.longValue());
    }

    long computeIfAbsent(byte key, @NotNull ByteFunction<? extends Long> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(byte, ByteFunction)
     */
    @Deprecated
    default Long computeIfAbsent(Byte key, @NotNull Function<? super Byte, ? extends Long> mappingFunction) {
        return this.computeIfAbsent(key.byteValue(), (Byte l_t) -> mappingFunction.apply(l_t));
    }

    long computeIfPresent(byte key, @NotNull ByteLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(byte, ByteLongBiFunction)
     */
    @Deprecated
    default Long computeIfPresent(Byte key, @NotNull BiFunction<? super Byte, ? super Long, ? extends Long> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.byteValue(), (byte l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long compute(byte key, @NotNull ByteLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(byte, ByteLongBiFunction)
     */
    @Deprecated
    default Long compute(Byte key, @NotNull BiFunction<? super Byte, ? super Long, ? extends Long> remappingFunction) {
        return this.compute(key.byteValue(), (byte l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long merge(byte key, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(byte, long, LongLongBiFunction)
     */
    @Deprecated
    default Long merge(Byte key, @NotNull Long value, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(key.byteValue(), value.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long update(byte key, @NotNull LongUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(byte, LongUnaryOperator)
     */
    @Deprecated
    default Long update(Byte key, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(key.byteValue(), (long l_t) -> updateFunction.apply(l_t).longValue());
    }

    long remapping(byte key, @NotNull ByteLongBiFunction<? extends Byte> remappingFunction, LongLongBiFunction<? extends Long> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(byte, ByteLongBiFunction, LongLongBiFunction)
     */
    @Deprecated
    default Long remapping(Byte key, @NotNull BiFunction<? super Byte, ? super Long, ? extends Byte> remappingFunction, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.byteValue(), (byte l_t, long l_u) -> remappingFunction.apply(l_t, l_u), (long l_t, long l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(long)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Long)) return false;
        return this.containsValue(((Long) value).longValue());
    }

    void forEach(@NotNull ByteLongBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ByteLongBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Byte, ? super Long> action) {
        this.forEach((byte l_t, long l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ByteLongBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ByteLongBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Byte, ? super Long, ? extends Long> function) {
        this.replaceAll((byte l_t, long l_u) -> function.apply(l_t, l_u).longValue());
    }

    boolean removeIf(@NotNull ByteLongBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ByteLongBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Byte, ? super Long> filter) {
        return this.removeIf((byte l_t, long l_u) -> filter.test(l_t, l_u));
    }

    long getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Long getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    long setDefaultReturnValue(long newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(long)
     */
    @Deprecated
    default Long setDefaultReturnValue(Long newDefault) {
        return this.setDefaultReturnValue(newDefault.longValue());
    }

    @NotNull
    ByteSet keySet();

    @NotNull
    LongCollection values();

    @NotNull
    EntrySetExt<ByteLongMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Byte, Long>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Byte, Long> {
        byte getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Byte getKey() {
            return this.getKeyRaw();
        }

        long getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Long getValue() {
            return this.getValueRaw();
        }

        long setValue(long newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(long)
         */
        @Deprecated
        default Long setValue(Long value) {
            return this.setValue(value.longValue());
        }
    }

}
