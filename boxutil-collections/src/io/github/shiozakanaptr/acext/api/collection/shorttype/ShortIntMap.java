package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntCollection;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface ShortIntMap extends MapExt<Short, Integer>, ShortToIntFunction {
    default int applyAs(short key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(short)
     */
    @Deprecated
    default Integer apply(Short key) {
        return this.get(key);
    }

    int get(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(short)
     */
    @Deprecated
    default Integer get(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.get(((Short) key).shortValue());
    }

    int getOrDefault(short key, int defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(short, int)
     */
    @Deprecated
    default Integer getOrDefault(Object key, Integer defaultValue) {
        if (key == null || !(key instanceof Short)) return defaultValue;
        return this.getOrDefault(((Short) key).shortValue(), defaultValue.intValue());
    }

    int put(short key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, int)
     */
    @Deprecated
    default Integer put(Short key, Integer value) {
        return this.put(key.shortValue(), value.intValue());
    }

    int putIfAbsent(short key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(short, int)
     */
    @Deprecated
    default Integer putIfAbsent(Short key, Integer value) {
        return this.putIfAbsent(key.shortValue(), value.intValue());
    }

    int getAndAdd(short key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(short, int)
     */
    @Deprecated
    default Integer getAndAdd(Short key, Integer value) {
        return this.getAndAdd(key.shortValue(), value.intValue());
    }

    int remove(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short)
     */
    @Deprecated
    default Integer remove(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.remove(((Short) key).shortValue());
    }

    boolean remove(short key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short, int)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Short)) return false;
        if (value == null || !(value instanceof Integer)) return false;
        return this.remove(((Short) key).shortValue(), ((Integer) value).intValue());
    }

    int replace(short key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, int)
     */
    @Deprecated
    default Integer replace(Short key, Integer value) {
        if (key == null) return null;
        return this.replace(key.shortValue(), value.intValue());
    }

    boolean replace(short key, int oldValue, int newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, int, int)
     */
    @Deprecated
    default boolean replace(Short key, Integer oldValue, Integer newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.shortValue(), oldValue.intValue(), newValue.intValue());
    }

    int computeIfAbsent(short key, @NotNull ShortFunction<? extends Integer> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(short, ShortFunction)
     */
    @Deprecated
    default Integer computeIfAbsent(Short key, @NotNull Function<? super Short, ? extends Integer> mappingFunction) {
        return this.computeIfAbsent(key.shortValue(), (Short l_t) -> mappingFunction.apply(l_t));
    }

    int computeIfPresent(short key, @NotNull ShortIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(short, ShortIntBiFunction)
     */
    @Deprecated
    default Integer computeIfPresent(Short key, @NotNull BiFunction<? super Short, ? super Integer, ? extends Integer> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.shortValue(), (short l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int compute(short key, @NotNull ShortIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(short, ShortIntBiFunction)
     */
    @Deprecated
    default Integer compute(Short key, @NotNull BiFunction<? super Short, ? super Integer, ? extends Integer> remappingFunction) {
        return this.compute(key.shortValue(), (short l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int merge(short key, int value, @NotNull IntIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(short, int, IntIntBiFunction)
     */
    @Deprecated
    default Integer merge(Short key, @NotNull Integer value, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return this.merge(key.shortValue(), value.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int update(short key, @NotNull IntUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(short, IntUnaryOperator)
     */
    @Deprecated
    default Integer update(Short key, @NotNull Function<? super Integer, ? extends Integer> updateFunction) {
        return this.update(key.shortValue(), (int l_t) -> updateFunction.apply(l_t).intValue());
    }

    int remapping(short key, @NotNull ShortIntBiFunction<? extends Short> remappingFunction, IntIntBiFunction<? extends Integer> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortIntBiFunction, IntIntBiFunction)
     */
    @Deprecated
    default Integer remapping(Short key, @NotNull BiFunction<? super Short, ? super Integer, ? extends Short> remappingFunction, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.shortValue(), (short l_t, int l_u) -> remappingFunction.apply(l_t, l_u), (int l_t, int l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(int)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Integer)) return false;
        return this.containsValue(((Integer) value).intValue());
    }

    void forEach(@NotNull ShortIntBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ShortIntBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Short, ? super Integer> action) {
        this.forEach((short l_t, int l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ShortIntBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ShortIntBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Short, ? super Integer, ? extends Integer> function) {
        this.replaceAll((short l_t, int l_u) -> function.apply(l_t, l_u).intValue());
    }

    boolean removeIf(@NotNull ShortIntBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ShortIntBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Short, ? super Integer> filter) {
        return this.removeIf((short l_t, int l_u) -> filter.test(l_t, l_u));
    }

    int getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Integer getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    int setDefaultReturnValue(int newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(int)
     */
    @Deprecated
    default Integer setDefaultReturnValue(Integer newDefault) {
        return this.setDefaultReturnValue(newDefault.intValue());
    }

    @NotNull
    ShortSet keySet();

    @NotNull
    IntCollection values();

    @NotNull
    EntrySetExt<ShortIntMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Short, Integer>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Short, Integer> {
        short getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Short getKey() {
            return this.getKeyRaw();
        }

        int getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Integer getValue() {
            return this.getValueRaw();
        }

        int setValue(int newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(int)
         */
        @Deprecated
        default Integer setValue(Integer value) {
            return this.setValue(value.intValue());
        }
    }

}
