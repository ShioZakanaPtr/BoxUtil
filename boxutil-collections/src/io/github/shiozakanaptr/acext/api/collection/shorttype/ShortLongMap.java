package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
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
public interface ShortLongMap extends MapExt<Short, Long>, ShortToLongFunction {
    default long applyAs(short key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(short)
     */
    @Deprecated
    default Long apply(Short key) {
        return this.get(key);
    }

    long get(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(short)
     */
    @Deprecated
    default Long get(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.get(((Short) key).shortValue());
    }

    long getOrDefault(short key, long defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(short, long)
     */
    @Deprecated
    default Long getOrDefault(Object key, Long defaultValue) {
        if (key == null || !(key instanceof Short)) return defaultValue;
        return this.getOrDefault(((Short) key).shortValue(), defaultValue.longValue());
    }

    long put(short key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, long)
     */
    @Deprecated
    default Long put(Short key, Long value) {
        return this.put(key.shortValue(), value.longValue());
    }

    long putIfAbsent(short key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(short, long)
     */
    @Deprecated
    default Long putIfAbsent(Short key, Long value) {
        return this.putIfAbsent(key.shortValue(), value.longValue());
    }

    long getAndAdd(short key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(short, long)
     */
    @Deprecated
    default Long getAndAdd(Short key, Long value) {
        return this.getAndAdd(key.shortValue(), value.longValue());
    }

    long remove(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short)
     */
    @Deprecated
    default Long remove(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.remove(((Short) key).shortValue());
    }

    boolean remove(short key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short, long)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Short)) return false;
        if (value == null || !(value instanceof Long)) return false;
        return this.remove(((Short) key).shortValue(), ((Long) value).longValue());
    }

    long replace(short key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, long)
     */
    @Deprecated
    default Long replace(Short key, Long value) {
        if (key == null) return null;
        return this.replace(key.shortValue(), value.longValue());
    }

    boolean replace(short key, long oldValue, long newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, long, long)
     */
    @Deprecated
    default boolean replace(Short key, Long oldValue, Long newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.shortValue(), oldValue.longValue(), newValue.longValue());
    }

    long computeIfAbsent(short key, @NotNull ShortFunction<? extends Long> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(short, ShortFunction)
     */
    @Deprecated
    default Long computeIfAbsent(Short key, @NotNull Function<? super Short, ? extends Long> mappingFunction) {
        return this.computeIfAbsent(key.shortValue(), (Short l_t) -> mappingFunction.apply(l_t));
    }

    long computeIfPresent(short key, @NotNull ShortLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(short, ShortLongBiFunction)
     */
    @Deprecated
    default Long computeIfPresent(Short key, @NotNull BiFunction<? super Short, ? super Long, ? extends Long> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.shortValue(), (short l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long compute(short key, @NotNull ShortLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(short, ShortLongBiFunction)
     */
    @Deprecated
    default Long compute(Short key, @NotNull BiFunction<? super Short, ? super Long, ? extends Long> remappingFunction) {
        return this.compute(key.shortValue(), (short l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long merge(short key, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(short, long, LongLongBiFunction)
     */
    @Deprecated
    default Long merge(Short key, @NotNull Long value, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(key.shortValue(), value.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long update(short key, @NotNull LongUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(short, LongUnaryOperator)
     */
    @Deprecated
    default Long update(Short key, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(key.shortValue(), (long l_t) -> updateFunction.apply(l_t).longValue());
    }

    long remapping(short key, @NotNull ShortLongBiFunction<? extends Short> remappingFunction, LongLongBiFunction<? extends Long> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortLongBiFunction, LongLongBiFunction)
     */
    @Deprecated
    default Long remapping(Short key, @NotNull BiFunction<? super Short, ? super Long, ? extends Short> remappingFunction, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.shortValue(), (short l_t, long l_u) -> remappingFunction.apply(l_t, l_u), (long l_t, long l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull ShortLongBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ShortLongBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Short, ? super Long> action) {
        this.forEach((short l_t, long l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ShortLongBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ShortLongBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Short, ? super Long, ? extends Long> function) {
        this.replaceAll((short l_t, long l_u) -> function.apply(l_t, l_u).longValue());
    }

    boolean removeIf(@NotNull ShortLongBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ShortLongBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Short, ? super Long> filter) {
        return this.removeIf((short l_t, long l_u) -> filter.test(l_t, l_u));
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
    ShortSet keySet();

    @NotNull
    LongCollection values();

    @NotNull
    EntrySetExt<ShortLongMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Short, Long>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Short, Long> {
        short getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Short getKey() {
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
