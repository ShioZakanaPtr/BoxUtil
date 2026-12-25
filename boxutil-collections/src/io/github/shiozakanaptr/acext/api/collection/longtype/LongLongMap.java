package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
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
public interface LongLongMap extends MapExt<Long, Long>, LongToLongFunction {
    default long applyAs(long key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(long)
     */
    @Deprecated
    default Long apply(Long key) {
        return this.get(key);
    }

    long get(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long)
     */
    @Deprecated
    default Long get(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.get(((Long) key).longValue());
    }

    long getOrDefault(long key, long defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long)
     */
    @Deprecated
    default Long getOrDefault(Object key, Long defaultValue) {
        if (key == null || !(key instanceof Long)) return defaultValue;
        return this.getOrDefault(((Long) key).longValue(), defaultValue.longValue());
    }

    long put(long key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long)
     */
    @Deprecated
    default Long put(Long key, Long value) {
        return this.put(key.longValue(), value.longValue());
    }

    long putIfAbsent(long key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long)
     */
    @Deprecated
    default Long putIfAbsent(Long key, Long value) {
        return this.putIfAbsent(key.longValue(), value.longValue());
    }

    long getAndAdd(long key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, long)
     */
    @Deprecated
    default Long getAndAdd(Long key, Long value) {
        return this.getAndAdd(key.longValue(), value.longValue());
    }

    long remove(long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long)
     */
    @Deprecated
    default Long remove(Object key) {
        if (key == null || !(key instanceof Long)) return null;
        return this.remove(((Long) key).longValue());
    }

    boolean remove(long key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Long)) return false;
        if (value == null || !(value instanceof Long)) return false;
        return this.remove(((Long) key).longValue(), ((Long) value).longValue());
    }

    long replace(long key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long)
     */
    @Deprecated
    default Long replace(Long key, Long value) {
        if (key == null) return null;
        return this.replace(key.longValue(), value.longValue());
    }

    boolean replace(long key, long oldValue, long newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, long)
     */
    @Deprecated
    default boolean replace(Long key, Long oldValue, Long newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.longValue(), oldValue.longValue(), newValue.longValue());
    }

    long computeIfAbsent(long key, @NotNull LongFunction<? extends Long> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, LongFunction)
     */
    @Deprecated
    default Long computeIfAbsent(Long key, @NotNull Function<? super Long, ? extends Long> mappingFunction) {
        return this.computeIfAbsent(key.longValue(), (Long l_t) -> mappingFunction.apply(l_t));
    }

    long computeIfPresent(long key, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, LongLongBiFunction)
     */
    @Deprecated
    default Long computeIfPresent(Long key, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long compute(long key, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, LongLongBiFunction)
     */
    @Deprecated
    default Long compute(Long key, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.compute(key.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long merge(long key, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Long merge(Long key, @NotNull Long value, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(key.longValue(), value.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long update(long key, @NotNull LongUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, LongUnaryOperator)
     */
    @Deprecated
    default Long update(Long key, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(key.longValue(), (long l_t) -> updateFunction.apply(l_t).longValue());
    }

    long remapping(long key, @NotNull LongLongBiFunction<? extends Long> remappingFunction, LongLongBiFunction<? extends Long> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, LongLongBiFunction, LongLongBiFunction)
     */
    @Deprecated
    default Long remapping(Long key, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u), (long l_t, long l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull LongLongBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongLongBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Long, ? super Long> action) {
        this.forEach((long l_t, long l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull LongLongBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongLongBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Long, ? super Long, ? extends Long> function) {
        this.replaceAll((long l_t, long l_u) -> function.apply(l_t, l_u).longValue());
    }

    boolean removeIf(@NotNull LongLongBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongLongBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Long, ? super Long> filter) {
        return this.removeIf((long l_t, long l_u) -> filter.test(l_t, l_u));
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
    LongSet keySet();

    @NotNull
    LongCollection values();

    @NotNull
    EntrySetExt<LongLongMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Long, Long>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Long, Long> {
        long getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Long getKey() {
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
