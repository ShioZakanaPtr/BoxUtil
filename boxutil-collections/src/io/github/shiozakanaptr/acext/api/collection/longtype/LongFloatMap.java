package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.floattype.*;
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
public interface LongFloatMap extends MapExt<Long, Float>, LongToFloatFunction {
    default float applyAs(long key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Float apply(Long key) {
        return this.get(key);
    }

    float get(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long)
     */
    @Deprecated
    default Float get(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.get(((Long) key).longValue());
    }

    float getOrDefault(long key, float defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, float)
     */
    @Deprecated
    default Float getOrDefault(Object key, Float defaultValue) {
        if (key == null || !(key instanceof Long)) return defaultValue;
        return this.getOrDefault(((Long) key).longValue(), defaultValue.floatValue());
    }

    float put(long key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, float)
     */
    @Deprecated
    default Float put(Long key, Float value) {
        return this.put(key.longValue(), value.floatValue());
    }

    float putIfAbsent(long key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, float)
     */
    @Deprecated
    default Float putIfAbsent(Long key, Float value) {
        return this.putIfAbsent(key.longValue(), value.floatValue());
    }

    float getAndAdd(long key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, float)
     */
    @Deprecated
    default Float getAndAdd(Long key, Float value) {
        return this.getAndAdd(key.longValue(), value.floatValue());
    }

    float remove(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long)
     */
    @Deprecated
    default Float remove(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.remove(((Long) key).longValue());
    }

    boolean remove(long key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, float)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Long)) return false;
        if (value == null || !(value instanceof Float)) return false;
        return this.remove(((Long) key).longValue(), ((Float) value).floatValue());
    }

    float replace(long key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, float)
     */
    @Deprecated
    default Float replace(Long key, Float value) {
        if (key == null) return null;
        return this.replace(key.longValue(), value.floatValue());
    }

    boolean replace(long key, float oldValue, float newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, float, float)
     */
    @Deprecated
    default boolean replace(Long key, Float oldValue, Float newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.longValue(), oldValue.floatValue(), newValue.floatValue());
    }

    float computeIfAbsent(long key, @NotNull LongFunction<? extends Float> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, LongFunction)
     */
    @Deprecated
    default Float computeIfAbsent(Long key, @NotNull Function<? super Long, ? extends Float> mappingFunction) {
        return this.computeIfAbsent(key.longValue(), (Long l_t) -> mappingFunction.apply(l_t));
    }

    float computeIfPresent(long key, @NotNull LongFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, LongFloatBiFunction)
     */
    @Deprecated
    default Float computeIfPresent(Long key, @NotNull BiFunction<? super Long, ? super Float, ? extends Float> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.longValue(), (long l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float compute(long key, @NotNull LongFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, LongFloatBiFunction)
     */
    @Deprecated
    default Float compute(Long key, @NotNull BiFunction<? super Long, ? super Float, ? extends Float> remappingFunction) {
        return this.compute(key.longValue(), (long l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float merge(long key, float value, @NotNull FloatFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float merge(Long key, @NotNull Float value, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return this.merge(key.longValue(), value.floatValue(), (float l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float update(long key, @NotNull FloatUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, FloatUnaryOperator)
     */
    @Deprecated
    default Float update(Long key, @NotNull Function<? super Float, ? extends Float> updateFunction) {
        return this.update(key.longValue(), (float l_t) -> updateFunction.apply(l_t).floatValue());
    }

    float remapping(long key, @NotNull LongFloatBiFunction<? extends Long> remappingFunction, FloatFloatBiFunction<? extends Float> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, LongFloatBiFunction, FloatFloatBiFunction)
     */
    @Deprecated
    default Float remapping(Long key, @NotNull BiFunction<? super Long, ? super Float, ? extends Long> remappingFunction, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.longValue(), (long l_t, float l_u) -> remappingFunction.apply(l_t, l_u), (float l_t, float l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(float)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Float)) return false;
        return this.containsValue(((Float) value).floatValue());
    }

    void forEach(@NotNull LongFloatBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongFloatBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Long, ? super Float> action) {
        this.forEach((long l_t, float l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull LongFloatBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongFloatBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Long, ? super Float, ? extends Float> function) {
        this.replaceAll((long l_t, float l_u) -> function.apply(l_t, l_u).floatValue());
    }

    boolean removeIf(@NotNull LongFloatBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongFloatBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Long, ? super Float> filter) {
        return this.removeIf((long l_t, float l_u) -> filter.test(l_t, l_u));
    }

    float getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Float getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    float setDefaultReturnValue(float newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(float)
     */
    @Deprecated
    default Float setDefaultReturnValue(Float newDefault) {
        return this.setDefaultReturnValue(newDefault.floatValue());
    }

    @NotNull
    LongSet keySet();

    @NotNull
    FloatCollection values();

    @NotNull
    EntrySetExt<LongFloatMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Long, Float>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Long, Float> {
        long getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Long getKey() {
            return this.getKeyRaw();
        }

        float getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Float getValue() {
            return this.getValueRaw();
        }

        float setValue(float newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(float)
         */
        @Deprecated
        default Float setValue(Float value) {
            return this.setValue(value.floatValue());
        }
    }

}
