package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatCollection;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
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
public interface ShortFloatMap extends MapExt<Short, Float>, ShortToFloatFunction {
    default float applyAs(short key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(short)
     */
    @Deprecated
    default Float apply(Short key) {
        return this.get(key);
    }

    float get(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(short)
     */
    @Deprecated
    default Float get(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.get(((Short) key).shortValue());
    }

    float getOrDefault(short key, float defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(short, float)
     */
    @Deprecated
    default Float getOrDefault(Object key, Float defaultValue) {
        if (key == null || !(key instanceof Short)) return defaultValue;
        return this.getOrDefault(((Short) key).shortValue(), defaultValue.floatValue());
    }

    float put(short key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, float)
     */
    @Deprecated
    default Float put(Short key, Float value) {
        return this.put(key.shortValue(), value.floatValue());
    }

    float putIfAbsent(short key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(short, float)
     */
    @Deprecated
    default Float putIfAbsent(Short key, Float value) {
        return this.putIfAbsent(key.shortValue(), value.floatValue());
    }

    float getAndAdd(short key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(short, float)
     */
    @Deprecated
    default Float getAndAdd(Short key, Float value) {
        return this.getAndAdd(key.shortValue(), value.floatValue());
    }

    float remove(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short)
     */
    @Deprecated
    default Float remove(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.remove(((Short) key).shortValue());
    }

    boolean remove(short key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short, float)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Short)) return false;
        if (value == null || !(value instanceof Float)) return false;
        return this.remove(((Short) key).shortValue(), ((Float) value).floatValue());
    }

    float replace(short key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, float)
     */
    @Deprecated
    default Float replace(Short key, Float value) {
        if (key == null) return null;
        return this.replace(key.shortValue(), value.floatValue());
    }

    boolean replace(short key, float oldValue, float newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, float, float)
     */
    @Deprecated
    default boolean replace(Short key, Float oldValue, Float newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.shortValue(), oldValue.floatValue(), newValue.floatValue());
    }

    float computeIfAbsent(short key, @NotNull ShortFunction<? extends Float> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(short, ShortFunction)
     */
    @Deprecated
    default Float computeIfAbsent(Short key, @NotNull Function<? super Short, ? extends Float> mappingFunction) {
        return this.computeIfAbsent(key.shortValue(), (Short l_t) -> mappingFunction.apply(l_t));
    }

    float computeIfPresent(short key, @NotNull ShortFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(short, ShortFloatBiFunction)
     */
    @Deprecated
    default Float computeIfPresent(Short key, @NotNull BiFunction<? super Short, ? super Float, ? extends Float> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.shortValue(), (short l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float compute(short key, @NotNull ShortFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(short, ShortFloatBiFunction)
     */
    @Deprecated
    default Float compute(Short key, @NotNull BiFunction<? super Short, ? super Float, ? extends Float> remappingFunction) {
        return this.compute(key.shortValue(), (short l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float merge(short key, float value, @NotNull FloatFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(short, float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float merge(Short key, @NotNull Float value, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return this.merge(key.shortValue(), value.floatValue(), (float l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float update(short key, @NotNull FloatUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(short, FloatUnaryOperator)
     */
    @Deprecated
    default Float update(Short key, @NotNull Function<? super Float, ? extends Float> updateFunction) {
        return this.update(key.shortValue(), (float l_t) -> updateFunction.apply(l_t).floatValue());
    }

    float remapping(short key, @NotNull ShortFloatBiFunction<? extends Short> remappingFunction, FloatFloatBiFunction<? extends Float> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortFloatBiFunction, FloatFloatBiFunction)
     */
    @Deprecated
    default Float remapping(Short key, @NotNull BiFunction<? super Short, ? super Float, ? extends Short> remappingFunction, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.shortValue(), (short l_t, float l_u) -> remappingFunction.apply(l_t, l_u), (float l_t, float l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull ShortFloatBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ShortFloatBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Short, ? super Float> action) {
        this.forEach((short l_t, float l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ShortFloatBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ShortFloatBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Short, ? super Float, ? extends Float> function) {
        this.replaceAll((short l_t, float l_u) -> function.apply(l_t, l_u).floatValue());
    }

    boolean removeIf(@NotNull ShortFloatBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ShortFloatBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Short, ? super Float> filter) {
        return this.removeIf((short l_t, float l_u) -> filter.test(l_t, l_u));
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
    ShortSet keySet();

    @NotNull
    FloatCollection values();

    @NotNull
    EntrySetExt<ShortFloatMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Short, Float>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Short, Float> {
        short getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Short getKey() {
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
