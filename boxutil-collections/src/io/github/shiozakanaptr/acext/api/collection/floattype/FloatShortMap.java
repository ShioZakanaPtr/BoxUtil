package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortCollection;
import io.github.shiozakanaptr.acext.util.function.floattype.*;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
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
public interface FloatShortMap extends MapExt<Float, Short>, FloatToShortFunction {
    default short applyAs(float key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(float)
     */
    @Deprecated
    default Short apply(Float key) {
        return this.get(key);
    }

    short get(float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(float)
     */
    @Deprecated
    default Short get(Object key) {
        if (key == null || !(key instanceof Float)) return null;
        return this.get(((Float) key).floatValue());
    }

    short getOrDefault(float key, short defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(float, short)
     */
    @Deprecated
    default Short getOrDefault(Object key, Short defaultValue) {
        if (key == null || !(key instanceof Float)) return defaultValue;
        return this.getOrDefault(((Float) key).floatValue(), defaultValue.shortValue());
    }

    short put(float key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(float, short)
     */
    @Deprecated
    default Short put(Float key, Short value) {
        return this.put(key.floatValue(), value.shortValue());
    }

    short putIfAbsent(float key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(float, short)
     */
    @Deprecated
    default Short putIfAbsent(Float key, Short value) {
        return this.putIfAbsent(key.floatValue(), value.shortValue());
    }

    short getAndAdd(float key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(float, short)
     */
    @Deprecated
    default Short getAndAdd(Float key, Short value) {
        return this.getAndAdd(key.floatValue(), value.shortValue());
    }

    short remove(float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float)
     */
    @Deprecated
    default Short remove(Object key) {
        if (key == null || !(key instanceof Float)) return null;
        return this.remove(((Float) key).floatValue());
    }

    boolean remove(float key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float, short)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Float)) return false;
        if (value == null || !(value instanceof Short)) return false;
        return this.remove(((Float) key).floatValue(), ((Short) value).shortValue());
    }

    short replace(float key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, short)
     */
    @Deprecated
    default Short replace(Float key, Short value) {
        if (key == null) return null;
        return this.replace(key.floatValue(), value.shortValue());
    }

    boolean replace(float key, short oldValue, short newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, short, short)
     */
    @Deprecated
    default boolean replace(Float key, Short oldValue, Short newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.floatValue(), oldValue.shortValue(), newValue.shortValue());
    }

    short computeIfAbsent(float key, @NotNull FloatFunction<? extends Short> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(float, FloatFunction)
     */
    @Deprecated
    default Short computeIfAbsent(Float key, @NotNull Function<? super Float, ? extends Short> mappingFunction) {
        return this.computeIfAbsent(key.floatValue(), (Float l_t) -> mappingFunction.apply(l_t));
    }

    short computeIfPresent(float key, @NotNull FloatShortBiFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(float, FloatShortBiFunction)
     */
    @Deprecated
    default Short computeIfPresent(Float key, @NotNull BiFunction<? super Float, ? super Short, ? extends Short> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.floatValue(), (float l_t, short l_u) -> remappingFunction.apply(l_t, l_u));
    }

    short compute(float key, @NotNull FloatShortBiFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(float, FloatShortBiFunction)
     */
    @Deprecated
    default Short compute(Float key, @NotNull BiFunction<? super Float, ? super Short, ? extends Short> remappingFunction) {
        return this.compute(key.floatValue(), (float l_t, short l_u) -> remappingFunction.apply(l_t, l_u));
    }

    short merge(float key, short value, @NotNull ShortShortBiFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(float, short, ShortShortBiFunction)
     */
    @Deprecated
    default Short merge(Float key, @NotNull Short value, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> remappingFunction) {
        return this.merge(key.floatValue(), value.shortValue(), (short l_t, short l_u) -> remappingFunction.apply(l_t, l_u));
    }

    short update(float key, @NotNull ShortUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(float, ShortUnaryOperator)
     */
    @Deprecated
    default Short update(Float key, @NotNull Function<? super Short, ? extends Short> updateFunction) {
        return this.update(key.floatValue(), (short l_t) -> updateFunction.apply(l_t).shortValue());
    }

    short remapping(float key, @NotNull FloatShortBiFunction<? extends Float> remappingFunction, ShortShortBiFunction<? extends Short> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(float, FloatShortBiFunction, ShortShortBiFunction)
     */
    @Deprecated
    default Short remapping(Float key, @NotNull BiFunction<? super Float, ? super Short, ? extends Float> remappingFunction, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.floatValue(), (float l_t, short l_u) -> remappingFunction.apply(l_t, l_u), (short l_t, short l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(short)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Short)) return false;
        return this.containsValue(((Short) value).shortValue());
    }

    void forEach(@NotNull FloatShortBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(FloatShortBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Float, ? super Short> action) {
        this.forEach((float l_t, short l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull FloatShortBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(FloatShortBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Float, ? super Short, ? extends Short> function) {
        this.replaceAll((float l_t, short l_u) -> function.apply(l_t, l_u).shortValue());
    }

    boolean removeIf(@NotNull FloatShortBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(FloatShortBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Float, ? super Short> filter) {
        return this.removeIf((float l_t, short l_u) -> filter.test(l_t, l_u));
    }

    short getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Short getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    short setDefaultReturnValue(short newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(short)
     */
    @Deprecated
    default Short setDefaultReturnValue(Short newDefault) {
        return this.setDefaultReturnValue(newDefault.shortValue());
    }

    @NotNull
    FloatSet keySet();

    @NotNull
    ShortCollection values();

    @NotNull
    EntrySetExt<FloatShortMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Float, Short>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Float, Short> {
        float getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Float getKey() {
            return this.getKeyRaw();
        }

        short getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Short getValue() {
            return this.getValueRaw();
        }

        short setValue(short newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(short)
         */
        @Deprecated
        default Short setValue(Short value) {
            return this.setValue(value.shortValue());
        }
    }

}
