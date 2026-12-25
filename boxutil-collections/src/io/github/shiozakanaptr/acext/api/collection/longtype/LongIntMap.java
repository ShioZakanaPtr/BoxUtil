package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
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
public interface LongIntMap extends MapExt<Long, Integer>, LongToIntFunction {
    default int applyAs(long key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Integer apply(Long key) {
        return this.get(key);
    }

    int get(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long)
     */
    @Deprecated
    default Integer get(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.get(((Long) key).longValue());
    }

    int getOrDefault(long key, int defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, int)
     */
    @Deprecated
    default Integer getOrDefault(Object key, Integer defaultValue) {
        if (key == null || !(key instanceof Long)) return defaultValue;
        return this.getOrDefault(((Long) key).longValue(), defaultValue.intValue());
    }

    int put(long key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, int)
     */
    @Deprecated
    default Integer put(Long key, Integer value) {
        return this.put(key.longValue(), value.intValue());
    }

    int putIfAbsent(long key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, int)
     */
    @Deprecated
    default Integer putIfAbsent(Long key, Integer value) {
        return this.putIfAbsent(key.longValue(), value.intValue());
    }

    int getAndAdd(long key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, int)
     */
    @Deprecated
    default Integer getAndAdd(Long key, Integer value) {
        return this.getAndAdd(key.longValue(), value.intValue());
    }

    int remove(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long)
     */
    @Deprecated
    default Integer remove(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.remove(((Long) key).longValue());
    }

    boolean remove(long key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, int)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Long)) return false;
        if (value == null || !(value instanceof Integer)) return false;
        return this.remove(((Long) key).longValue(), ((Integer) value).intValue());
    }

    int replace(long key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, int)
     */
    @Deprecated
    default Integer replace(Long key, Integer value) {
        if (key == null) return null;
        return this.replace(key.longValue(), value.intValue());
    }

    boolean replace(long key, int oldValue, int newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, int, int)
     */
    @Deprecated
    default boolean replace(Long key, Integer oldValue, Integer newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.longValue(), oldValue.intValue(), newValue.intValue());
    }

    int computeIfAbsent(long key, @NotNull LongFunction<? extends Integer> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, LongFunction)
     */
    @Deprecated
    default Integer computeIfAbsent(Long key, @NotNull Function<? super Long, ? extends Integer> mappingFunction) {
        return this.computeIfAbsent(key.longValue(), (Long l_t) -> mappingFunction.apply(l_t));
    }

    int computeIfPresent(long key, @NotNull LongIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, LongIntBiFunction)
     */
    @Deprecated
    default Integer computeIfPresent(Long key, @NotNull BiFunction<? super Long, ? super Integer, ? extends Integer> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.longValue(), (long l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int compute(long key, @NotNull LongIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, LongIntBiFunction)
     */
    @Deprecated
    default Integer compute(Long key, @NotNull BiFunction<? super Long, ? super Integer, ? extends Integer> remappingFunction) {
        return this.compute(key.longValue(), (long l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int merge(long key, int value, @NotNull IntIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, int, IntIntBiFunction)
     */
    @Deprecated
    default Integer merge(Long key, @NotNull Integer value, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return this.merge(key.longValue(), value.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int update(long key, @NotNull IntUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, IntUnaryOperator)
     */
    @Deprecated
    default Integer update(Long key, @NotNull Function<? super Integer, ? extends Integer> updateFunction) {
        return this.update(key.longValue(), (int l_t) -> updateFunction.apply(l_t).intValue());
    }

    int remapping(long key, @NotNull LongIntBiFunction<? extends Long> remappingFunction, IntIntBiFunction<? extends Integer> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, LongIntBiFunction, IntIntBiFunction)
     */
    @Deprecated
    default Integer remapping(Long key, @NotNull BiFunction<? super Long, ? super Integer, ? extends Long> remappingFunction, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.longValue(), (long l_t, int l_u) -> remappingFunction.apply(l_t, l_u), (int l_t, int l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull LongIntBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongIntBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Long, ? super Integer> action) {
        this.forEach((long l_t, int l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull LongIntBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongIntBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Long, ? super Integer, ? extends Integer> function) {
        this.replaceAll((long l_t, int l_u) -> function.apply(l_t, l_u).intValue());
    }

    boolean removeIf(@NotNull LongIntBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongIntBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Long, ? super Integer> filter) {
        return this.removeIf((long l_t, int l_u) -> filter.test(l_t, l_u));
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
    LongSet keySet();

    @NotNull
    IntCollection values();

    @NotNull
    EntrySetExt<LongIntMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Long, Integer>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Long, Integer> {
        long getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Long getKey() {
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
