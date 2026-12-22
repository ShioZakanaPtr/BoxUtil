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
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.get(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    long getOrDefault(long keyA, long keyB, long defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, long)
     */
    @Deprecated
    default Long getOrDefault(Object keyA, Object keyB, Long defaultValue) {
        if (keyA != null && !(keyA instanceof Long)) return defaultValue;
        if (keyB != null && !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, defaultValue != null ? defaultValue.longValue() : (long) 0);
    }

    long put(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, long)
     */
    @Deprecated
    default Long put(Long keyA, Long keyB, Long value) {
        return this.put(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.longValue() : (long) 0);
    }

    long putIfAbsent(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, long)
     */
    @Deprecated
    default Long putIfAbsent(Long keyA, Long keyB, Long value) {
        return this.putIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.longValue() : (long) 0);
    }

    long remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Long remove(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    boolean remove(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, long)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA != null && !(keyA instanceof Long)) return false;
        if (keyB != null && !(keyB instanceof Long)) return false;
        if (value != null && !(value instanceof Long)) return false;
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, value != null ? ((Long) value).longValue() : (long) 0);
    }

    long replace(long keyA, long keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, long)
     */
    @Deprecated
    default Long replace(Long keyA, Long keyB, Long value) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.longValue() : (long) 0);
    }

    boolean replace(long keyA, long keyB, long oldValue, long newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, long, long)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Long oldValue, Long newValue) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, oldValue != null ? oldValue.longValue() : (long) 0, newValue != null ? newValue.longValue() : (long) 0);
    }

    long computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Long> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Long computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mappingFunction) {
        return this.computeIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    long computeIfPresent(long keyA, long keyB, @NotNull LongLongLongTeFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongLongTeFunction)
     */
    @Deprecated
    default Long computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.computeIfPresent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    long compute(long keyA, long keyB, @NotNull LongLongLongTeFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongLongTeFunction)
     */
    @Deprecated
    default Long compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.compute(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    long merge(long keyA, long keyB, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, long, LongLongBiFunction)
     */
    @Deprecated
    default Long merge(Long keyA, Long keyB, @NotNull Long value, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long update(long keyA, long keyB, @NotNull LongUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, LongUnaryOperator)
     */
    @Deprecated
    default Long update(Long keyA, Long keyB, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t) -> {
            final Long result;
            return (result = updateFunction.apply(l_t)) != null ? result : (long) 0;
        });
    }

    long remapping(long keyA, long keyB, @NotNull LongLongLongTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull LongLongBiFunction<? extends Long> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongLongTeFunction, LongLongBiFunction)
     */
    @Deprecated
    default Long remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Long, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mergeFunction) {
        return this.remapping(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v), (long l_t, long l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(long fromA, long fromB, long toA, long toB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(long, long, long, long)
     */
    @Deprecated
    default boolean swapAt(Long fromA, Long fromB, Long toA, Long toB) {
        return this.swapAt(fromA != null ? fromA.longValue() : (long) 0, fromB != null ? fromB.longValue() : (long) 0, toA != null ? toA.longValue() : (long) 0, toB != null ? toB.longValue() : (long) 0);
    }

    boolean containsKey(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(long, long)
     */
    @Deprecated
    default boolean containsKey(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return false;
        if (keyB != null && !(keyB instanceof Long)) return false;
        return this.containsKey(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    boolean containsFirstKey(long keyA);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsFirstKey(long)
     */
    @Deprecated
    default boolean containsFirstKey(Object keyA) {
        if (keyA != null && !(keyA instanceof Long)) return false;
        return this.containsFirstKey(keyA != null ? ((Long) keyA).longValue() : (long) 0);
    }

    boolean containsSecondKey(long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsSecondKey(long)
     */
    @Deprecated
    default boolean containsSecondKey(Object keyB) {
        if (keyB != null && !(keyB instanceof Long)) return false;
        return this.containsSecondKey(keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    boolean containsValue(long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(long)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value != null && !(value instanceof Long)) return false;
        return this.containsValue(value != null ? ((Long) value).longValue() : (long) 0);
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
        this.replaceAll((long l_t, long l_u, long l_v) -> {
            final Long result;
            return (result = function.apply(l_t, l_u, l_v)) != null ? result : (long) 0;
        });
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
        return this.setDefaultReturnValue(newDefault != null ? newDefault.longValue() : (long) 0);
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
            return this.setValue(newValue != null ? newValue.longValue() : (long) 0);
        }
    }
}
