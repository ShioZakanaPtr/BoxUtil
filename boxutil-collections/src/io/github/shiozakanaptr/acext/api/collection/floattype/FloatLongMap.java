package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.util.function.floattype.*;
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
public interface FloatLongMap extends MapExt<Float, Long>, FloatToLongFunction {
    default long applyAs(float key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(float)
     */
    @Deprecated
    default Long apply(Float key) {
        return this.get(key);
    }

    long get(float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(float)
     */
    @Deprecated
    default Long get(Object key) {
        if (key == null || !(key instanceof Float)) return null;
        return this.get(((Float) key).floatValue());
    }

    long getOrDefault(float key, long defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(float, long)
     */
    @Deprecated
    default Long getOrDefault(Object key, Long defaultValue) {
        if (key == null || !(key instanceof Float)) return defaultValue;
        return this.getOrDefault(((Float) key).floatValue(), defaultValue.longValue());
    }

    long put(float key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(float, long)
     */
    @Deprecated
    default Long put(Float key, Long value) {
        return this.put(key.floatValue(), value.longValue());
    }

    long putIfAbsent(float key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(float, long)
     */
    @Deprecated
    default Long putIfAbsent(Float key, Long value) {
        return this.putIfAbsent(key.floatValue(), value.longValue());
    }

    long getAndAdd(float key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(float, long)
     */
    @Deprecated
    default Long getAndAdd(Float key, Long value) {
        return this.getAndAdd(key.floatValue(), value.longValue());
    }

    long remove(float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float)
     */
    @Deprecated
    default Long remove(Object key) {
        if (key == null || !(key instanceof Float)) return null;
        return this.remove(((Float) key).floatValue());
    }

    boolean remove(float key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float, long)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Float)) return false;
        if (value == null || !(value instanceof Long)) return false;
        return this.remove(((Float) key).floatValue(), ((Long) value).longValue());
    }

    long replace(float key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, long)
     */
    @Deprecated
    default Long replace(Float key, Long value) {
        if (key == null) return null;
        return this.replace(key.floatValue(), value.longValue());
    }

    boolean replace(float key, long oldValue, long newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, long, long)
     */
    @Deprecated
    default boolean replace(Float key, Long oldValue, Long newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.floatValue(), oldValue.longValue(), newValue.longValue());
    }

    long computeIfAbsent(float key, @NotNull FloatFunction<? extends Long> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(float, FloatFunction)
     */
    @Deprecated
    default Long computeIfAbsent(Float key, @NotNull Function<? super Float, ? extends Long> mappingFunction) {
        return this.computeIfAbsent(key.floatValue(), (Float l_t) -> mappingFunction.apply(l_t));
    }

    long computeIfPresent(float key, @NotNull FloatLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(float, FloatLongBiFunction)
     */
    @Deprecated
    default Long computeIfPresent(Float key, @NotNull BiFunction<? super Float, ? super Long, ? extends Long> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.floatValue(), (float l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long compute(float key, @NotNull FloatLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(float, FloatLongBiFunction)
     */
    @Deprecated
    default Long compute(Float key, @NotNull BiFunction<? super Float, ? super Long, ? extends Long> remappingFunction) {
        return this.compute(key.floatValue(), (float l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long merge(float key, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(float, long, LongLongBiFunction)
     */
    @Deprecated
    default Long merge(Float key, @NotNull Long value, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(key.floatValue(), value.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long update(float key, @NotNull LongUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(float, LongUnaryOperator)
     */
    @Deprecated
    default Long update(Float key, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(key.floatValue(), (long l_t) -> updateFunction.apply(l_t).longValue());
    }

    long remapping(float key, @NotNull FloatLongBiFunction<? extends Float> remappingFunction, LongLongBiFunction<? extends Long> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(float, FloatLongBiFunction, LongLongBiFunction)
     */
    @Deprecated
    default Long remapping(Float key, @NotNull BiFunction<? super Float, ? super Long, ? extends Float> remappingFunction, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.floatValue(), (float l_t, long l_u) -> remappingFunction.apply(l_t, l_u), (long l_t, long l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull FloatLongBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(FloatLongBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Float, ? super Long> action) {
        this.forEach((float l_t, long l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull FloatLongBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(FloatLongBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Float, ? super Long, ? extends Long> function) {
        this.replaceAll((float l_t, long l_u) -> function.apply(l_t, l_u).longValue());
    }

    boolean removeIf(@NotNull FloatLongBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(FloatLongBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Float, ? super Long> filter) {
        return this.removeIf((float l_t, long l_u) -> filter.test(l_t, l_u));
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
    FloatSet keySet();

    @NotNull
    LongCollection values();

    @NotNull
    EntrySetExt<FloatLongMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Float, Long>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Float, Long> {
        float getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Float getKey() {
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
