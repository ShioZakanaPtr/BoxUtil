package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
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
public interface IntIntMap extends MapExt<Integer, Integer>, IntToIntFunction {
    default int applyAs(int key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Integer apply(Integer key) {
        return this.get(key);
    }

    int get(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int)
     */
    @Deprecated
    default Integer get(Object key) {
        if (key == null || !(key instanceof Integer)) return null;
        return this.get(((Integer) key).intValue());
    }

    int getOrDefault(int key, int defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, int)
     */
    @Deprecated
    default Integer getOrDefault(Object key, Integer defaultValue) {
        if (key == null || !(key instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) key).intValue(), defaultValue.intValue());
    }

    int put(int key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, int)
     */
    @Deprecated
    default Integer put(Integer key, Integer value) {
        return this.put(key.intValue(), value.intValue());
    }

    int putIfAbsent(int key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, int)
     */
    @Deprecated
    default Integer putIfAbsent(Integer key, Integer value) {
        return this.putIfAbsent(key.intValue(), value.intValue());
    }

    int getAndAdd(int key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, int)
     */
    @Deprecated
    default Integer getAndAdd(Integer key, Integer value) {
        return this.getAndAdd(key.intValue(), value.intValue());
    }

    int remove(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int)
     */
    @Deprecated
    default Integer remove(Object key) {
        if (key == null || !(key instanceof Integer)) return null;
        return this.remove(((Integer) key).intValue());
    }

    boolean remove(int key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Integer)) return false;
        if (value == null || !(value instanceof Integer)) return false;
        return this.remove(((Integer) key).intValue(), ((Integer) value).intValue());
    }

    int replace(int key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int)
     */
    @Deprecated
    default Integer replace(Integer key, Integer value) {
        if (key == null) return null;
        return this.replace(key.intValue(), value.intValue());
    }

    boolean replace(int key, int oldValue, int newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, int)
     */
    @Deprecated
    default boolean replace(Integer key, Integer oldValue, Integer newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.intValue(), oldValue.intValue(), newValue.intValue());
    }

    int computeIfAbsent(int key, @NotNull IntFunction<? extends Integer> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, IntFunction)
     */
    @Deprecated
    default Integer computeIfAbsent(Integer key, @NotNull Function<? super Integer, ? extends Integer> mappingFunction) {
        return this.computeIfAbsent(key.intValue(), (Integer l_t) -> mappingFunction.apply(l_t));
    }

    int computeIfPresent(int key, @NotNull IntIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, IntIntBiFunction)
     */
    @Deprecated
    default Integer computeIfPresent(Integer key, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int compute(int key, @NotNull IntIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, IntIntBiFunction)
     */
    @Deprecated
    default Integer compute(Integer key, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return this.compute(key.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int merge(int key, int value, @NotNull IntIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, int, IntIntBiFunction)
     */
    @Deprecated
    default Integer merge(Integer key, @NotNull Integer value, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return this.merge(key.intValue(), value.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int update(int key, @NotNull IntUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, IntUnaryOperator)
     */
    @Deprecated
    default Integer update(Integer key, @NotNull Function<? super Integer, ? extends Integer> updateFunction) {
        return this.update(key.intValue(), (int l_t) -> updateFunction.apply(l_t).intValue());
    }

    int remapping(int key, @NotNull IntIntBiFunction<? extends Integer> remappingFunction, IntIntBiFunction<? extends Integer> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, IntIntBiFunction, IntIntBiFunction)
     */
    @Deprecated
    default Integer remapping(Integer key, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u), (int l_t, int l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull IntIntBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntIntBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Integer, ? super Integer> action) {
        this.forEach((int l_t, int l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull IntIntBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntIntBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> function) {
        this.replaceAll((int l_t, int l_u) -> function.apply(l_t, l_u).intValue());
    }

    boolean removeIf(@NotNull IntIntBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntIntBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Integer, ? super Integer> filter) {
        return this.removeIf((int l_t, int l_u) -> filter.test(l_t, l_u));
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
    IntSet keySet();

    @NotNull
    IntCollection values();

    @NotNull
    EntrySetExt<IntIntMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Integer, Integer>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Integer, Integer> {
        int getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Integer getKey() {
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
