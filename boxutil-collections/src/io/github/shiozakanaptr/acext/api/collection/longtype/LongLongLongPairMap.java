package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.TeConsumer;
import io.github.shiozakanaptr.acext.util.function.TePredicate;
import io.github.shiozakanaptr.acext.util.function.TeFunction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.BiFunction;

/**
 * Type specialization interface.
 *
 * @see PairMap
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface LongLongLongPairMap extends PairMap<Long, Long, Long> {
    long get(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long, long)
     */
    @Deprecated
    default Long get(Object keyA, Object keyB) {
        if (keyA == null || !(keyA instanceof Long)) return null;
        if (keyB == null || !(keyB instanceof Long)) return null;
        return this.get(((Long) keyA).longValue(), ((Long) keyB).longValue());
    }

    long getOrDefault(long keyA, long keyB, long defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, long)
     */
    @Deprecated
    default Long getOrDefault(Object keyA, Object keyB, Long defaultValue) {
        if (keyA == null || !(keyA instanceof Long)) return defaultValue;
        if (keyB == null || !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(((Long) keyA).longValue(), ((Long) keyB).longValue(), defaultValue.longValue());
    }

    long put(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, long)
     */
    @Deprecated
    default Long put(Long keyA, Long keyB, Long value) {
        return this.put(keyA.longValue(), keyB.longValue(), value.longValue());
    }

    long putIfAbsent(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, long)
     */
    @Deprecated
    default Long putIfAbsent(Long keyA, Long keyB, Long value) {
        return this.putIfAbsent(keyA.longValue(), keyB.longValue(), value.longValue());
    }

    long getAndAdd(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, long, long)
     */
    @Deprecated
    default Long getAndAdd(Long keyA, Long keyB, Long value) {
        return this.getAndAdd(keyA.longValue(), keyB.longValue(), value.longValue());
    }

    long remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Long remove(Object keyA, Object keyB) {
        if (keyA == null || !(keyA instanceof Long)) return null;
        if (keyB == null || !(keyB instanceof Long)) return null;
        return this.remove(((Long) keyA).longValue(), ((Long) keyB).longValue());
    }

    boolean remove(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, long)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA == null || !(keyA instanceof Long)) return false;
        if (keyB == null || !(keyB instanceof Long)) return false;
        if (value == null || !(value instanceof Long)) return false;
        return this.remove(((Long) keyA).longValue(), ((Long) keyB).longValue(), ((Long) value).longValue());
    }

    long replace(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, long)
     */
    @Deprecated
    default Long replace(Long keyA, Long keyB, Long value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.longValue(), keyB.longValue(), value.longValue());
    }

    boolean replace(long keyA, long keyB, long oldValue, long newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, long, long)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Long oldValue, Long newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.longValue(), keyB.longValue(), oldValue.longValue(), newValue.longValue());
    }

    long computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Long> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Long computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mappingFunction) {
        return this.computeIfAbsent(keyA.longValue(), keyB.longValue(), (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    long computeIfPresent(long keyA, long keyB, @NotNull LongLongLongTeFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongLongTeFunction)
     */
    @Deprecated
    default Long computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Long, ? extends Long> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    long compute(long keyA, long keyB, @NotNull LongLongLongTeFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongLongTeFunction)
     */
    @Deprecated
    default Long compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.compute(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    long merge(long keyA, long keyB, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, long, LongLongBiFunction)
     */
    @Deprecated
    default Long merge(Long keyA, Long keyB, @NotNull Long value, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(keyA.longValue(), keyB.longValue(), value.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long update(long keyA, long keyB, @NotNull LongUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, LongUnaryOperator)
     */
    @Deprecated
    default Long update(Long keyA, Long keyB, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(keyA.longValue(), keyB.longValue(), (long l_t) -> updateFunction.apply(l_t).longValue());
    }

    long remapping(long keyA, long keyB, @NotNull LongLongLongTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull LongLongBiFunction<? extends Long> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongLongTeFunction, LongLongBiFunction)
     */
    @Deprecated
    default Long remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Long, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v), (long l_t, long l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(long fromA, long fromB, long toA, long toB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(long, long, long, long)
     */
    @Deprecated
    default boolean swapAt(Long fromA, Long fromB, Long toA, Long toB) {
        return this.swapAt(fromA.longValue(), fromB.longValue(), toA.longValue(), toB.longValue());
    }

    boolean containsKey(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(long, long)
     */
    @Deprecated
    default boolean containsKey(Object keyA, Object keyB) {
        if (keyA == null || !(keyA instanceof Long)) return false;
        if (keyB == null || !(keyB instanceof Long)) return false;
        return this.containsKey(((Long) keyA).longValue(), ((Long) keyB).longValue());
    }

    boolean containsFirstKey(long keyA);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsFirstKey(long)
     */
    @Deprecated
    default boolean containsFirstKey(Object keyA) {
        if (keyA == null || !(keyA instanceof Long)) return false;
        return this.containsFirstKey(((Long) keyA).longValue());
    }

    boolean containsSecondKey(long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsSecondKey(long)
     */
    @Deprecated
    default boolean containsSecondKey(Object keyB) {
        if (keyB == null || !(keyB instanceof Long)) return false;
        return this.containsSecondKey(((Long) keyB).longValue());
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

    void forEach(@NotNull LongLongLongTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongLongLongTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Long, ? super Long, ? super Long> action) {
        this.forEach((long l_t, long l_u, long l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull LongLongLongTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongLongLongTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Long, ? super Long, ? super Long, ? extends Long> function) {
        this.replaceAll((long l_t, long l_u, long l_v) -> function.apply(l_t, l_u, l_v).longValue());
    }

    boolean removeIf(@NotNull LongLongLongTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongLongLongTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Long, ? super Long, ? super Long> filter) {
        return this.removeIf((long l_t, long l_u, long l_v) -> filter.test(l_t, l_u, l_v));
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
    @NotNull
    default Long setDefaultReturnValue(@Nullable Long newDefault) {
        return this.setDefaultReturnValue(newDefault.longValue());
    }

    @NotNull
    LongCollection firstKeyCollection();

    @NotNull
    LongCollection secondKeyCollection();

    @NotNull
    LongCollection valueCollection();

    @NotNull
    EntrySetExt<LongLongLongPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Long, Long, Long>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Long, Long, Long> {
        long getFirstKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getFirstKeyRaw()
         */
        @Deprecated
        Long getFirstKey();

        long getSecondKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getSecondKeyRaw()
         */
        @Deprecated
        Long getSecondKey();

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
        default Long setValue(Long newValue) {
            return this.setValue(newValue.longValue());
        }
    }
}
