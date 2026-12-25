package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleCollection;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
import io.github.shiozakanaptr.acext.util.function.doubletype.*;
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
public interface ShortDoubleMap extends MapExt<Short, Double>, ShortToDoubleFunction {
    default double applyAs(short key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(short)
     */
    @Deprecated
    default Double apply(Short key) {
        return this.get(key);
    }

    double get(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(short)
     */
    @Deprecated
    default Double get(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.get(((Short) key).shortValue());
    }

    double getOrDefault(short key, double defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(short, double)
     */
    @Deprecated
    default Double getOrDefault(Object key, Double defaultValue) {
        if (key == null || !(key instanceof Short)) return defaultValue;
        return this.getOrDefault(((Short) key).shortValue(), defaultValue.doubleValue());
    }

    double put(short key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, double)
     */
    @Deprecated
    default Double put(Short key, Double value) {
        return this.put(key.shortValue(), value.doubleValue());
    }

    double putIfAbsent(short key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(short, double)
     */
    @Deprecated
    default Double putIfAbsent(Short key, Double value) {
        return this.putIfAbsent(key.shortValue(), value.doubleValue());
    }

    double getAndAdd(short key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(short, double)
     */
    @Deprecated
    default Double getAndAdd(Short key, Double value) {
        return this.getAndAdd(key.shortValue(), value.doubleValue());
    }

    double remove(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short)
     */
    @Deprecated
    default Double remove(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.remove(((Short) key).shortValue());
    }

    boolean remove(short key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short, double)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Short)) return false;
        if (value == null || !(value instanceof Double)) return false;
        return this.remove(((Short) key).shortValue(), ((Double) value).doubleValue());
    }

    double replace(short key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, double)
     */
    @Deprecated
    default Double replace(Short key, Double value) {
        if (key == null) return null;
        return this.replace(key.shortValue(), value.doubleValue());
    }

    boolean replace(short key, double oldValue, double newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, double, double)
     */
    @Deprecated
    default boolean replace(Short key, Double oldValue, Double newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.shortValue(), oldValue.doubleValue(), newValue.doubleValue());
    }

    double computeIfAbsent(short key, @NotNull ShortFunction<? extends Double> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(short, ShortFunction)
     */
    @Deprecated
    default Double computeIfAbsent(Short key, @NotNull Function<? super Short, ? extends Double> mappingFunction) {
        return this.computeIfAbsent(key.shortValue(), (Short l_t) -> mappingFunction.apply(l_t));
    }

    double computeIfPresent(short key, @NotNull ShortDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(short, ShortDoubleBiFunction)
     */
    @Deprecated
    default Double computeIfPresent(Short key, @NotNull BiFunction<? super Short, ? super Double, ? extends Double> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.shortValue(), (short l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double compute(short key, @NotNull ShortDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(short, ShortDoubleBiFunction)
     */
    @Deprecated
    default Double compute(Short key, @NotNull BiFunction<? super Short, ? super Double, ? extends Double> remappingFunction) {
        return this.compute(key.shortValue(), (short l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double merge(short key, double value, @NotNull DoubleDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(short, double, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double merge(Short key, @NotNull Double value, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        return this.merge(key.shortValue(), value.doubleValue(), (double l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double update(short key, @NotNull DoubleUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(short, DoubleUnaryOperator)
     */
    @Deprecated
    default Double update(Short key, @NotNull Function<? super Double, ? extends Double> updateFunction) {
        return this.update(key.shortValue(), (double l_t) -> updateFunction.apply(l_t).doubleValue());
    }

    double remapping(short key, @NotNull ShortDoubleBiFunction<? extends Short> remappingFunction, DoubleDoubleBiFunction<? extends Double> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortDoubleBiFunction, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double remapping(Short key, @NotNull BiFunction<? super Short, ? super Double, ? extends Short> remappingFunction, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.shortValue(), (short l_t, double l_u) -> remappingFunction.apply(l_t, l_u), (double l_t, double l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(double)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Double)) return false;
        return this.containsValue(((Double) value).doubleValue());
    }

    void forEach(@NotNull ShortDoubleBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ShortDoubleBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Short, ? super Double> action) {
        this.forEach((short l_t, double l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ShortDoubleBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ShortDoubleBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Short, ? super Double, ? extends Double> function) {
        this.replaceAll((short l_t, double l_u) -> function.apply(l_t, l_u).doubleValue());
    }

    boolean removeIf(@NotNull ShortDoubleBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ShortDoubleBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Short, ? super Double> filter) {
        return this.removeIf((short l_t, double l_u) -> filter.test(l_t, l_u));
    }

    double getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Double getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    double setDefaultReturnValue(double newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(double)
     */
    @Deprecated
    default Double setDefaultReturnValue(Double newDefault) {
        return this.setDefaultReturnValue(newDefault.doubleValue());
    }

    @NotNull
    ShortSet keySet();

    @NotNull
    DoubleCollection values();

    @NotNull
    EntrySetExt<ShortDoubleMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Short, Double>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Short, Double> {
        short getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Short getKey() {
            return this.getKeyRaw();
        }

        double getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Double getValue() {
            return this.getValueRaw();
        }

        double setValue(double newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(double)
         */
        @Deprecated
        default Double setValue(Double value) {
            return this.setValue(value.doubleValue());
        }
    }

}
