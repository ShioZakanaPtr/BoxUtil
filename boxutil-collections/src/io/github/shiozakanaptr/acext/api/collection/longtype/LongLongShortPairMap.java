package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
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
public interface LongLongShortPairMap extends PairMap<Long, Long, Short> {
    short get(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long, long)
     */
    @Deprecated
    default Short get(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.get(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    short getOrDefault(long keyA, long keyB, short defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, short)
     */
    @Deprecated
    default Short getOrDefault(Object keyA, Object keyB, Short defaultValue) {
        if (keyA != null && !(keyA instanceof Long)) return defaultValue;
        if (keyB != null && !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, defaultValue != null ? defaultValue.shortValue() : (short) 0);
    }

    short put(long keyA, long keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, short)
     */
    @Deprecated
    default Short put(Long keyA, Long keyB, Short value) {
        return this.put(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.shortValue() : (short) 0);
    }

    short putIfAbsent(long keyA, long keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, short)
     */
    @Deprecated
    default Short putIfAbsent(Long keyA, Long keyB, Short value) {
        return this.putIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.shortValue() : (short) 0);
    }

    short remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Short remove(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    boolean remove(long keyA, long keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, short)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA != null && !(keyA instanceof Long)) return false;
        if (keyB != null && !(keyB instanceof Long)) return false;
        if (value != null && !(value instanceof Short)) return false;
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, value != null ? ((Short) value).shortValue() : (short) 0);
    }

    short replace(long keyA, long keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, short)
     */
    @Deprecated
    default Short replace(Long keyA, Long keyB, Short value) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.shortValue() : (short) 0);
    }

    boolean replace(long keyA, long keyB, short oldValue, short newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, short, short)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Short oldValue, Short newValue) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, oldValue != null ? oldValue.shortValue() : (short) 0, newValue != null ? newValue.shortValue() : (short) 0);
    }

    short computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Short> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Short computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Short> mappingFunction) {
        return this.computeIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    short computeIfPresent(long keyA, long keyB, @NotNull LongLongShortTeFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongShortTeFunction)
     */
    @Deprecated
    default Short computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Short, ? extends Short> remappingFunction) {
        return this.computeIfPresent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, short l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    short compute(long keyA, long keyB, @NotNull LongLongShortTeFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongShortTeFunction)
     */
    @Deprecated
    default Short compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Short, ? extends Short> remappingFunction) {
        return this.compute(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, short l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    short merge(long keyA, long keyB, short value, @NotNull ShortShortBiFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, short, ShortShortBiFunction)
     */
    @Deprecated
    default Short merge(Long keyA, Long keyB, @NotNull Short value, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> remappingFunction) {
        return this.merge(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value.shortValue(), (short l_t, short l_u) -> remappingFunction.apply(l_t, l_u));
    }

    short update(long keyA, long keyB, @NotNull ShortUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, ShortUnaryOperator)
     */
    @Deprecated
    default Short update(Long keyA, Long keyB, @NotNull Function<? super Short, ? extends Short> updateFunction) {
        return this.update(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (short l_t) -> {
            final Short result;
            return (result = updateFunction.apply(l_t)) != null ? result : (short) 0;
        });
    }

    short remapping(long keyA, long keyB, @NotNull LongLongShortTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull ShortShortBiFunction<? extends Short> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongShortTeFunction, ShortShortBiFunction)
     */
    @Deprecated
    default Short remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Short, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> mergeFunction) {
        return this.remapping(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, short l_v) -> remappingFunction.apply(l_t, l_u, l_v), (short l_t, short l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(short)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value != null && !(value instanceof Short)) return false;
        return this.containsValue(value != null ? ((Short) value).shortValue() : (short) 0);
    }

    void forEach(@NotNull LongLongShortTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongLongShortTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Long, ? super Long, ? super Short> action) {
        this.forEach((long l_t, long l_u, short l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull LongLongShortTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongLongShortTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Long, ? super Long, ? super Short, ? extends Short> function) {
        this.replaceAll((long l_t, long l_u, short l_v) -> {
            final Short result;
            return (result = function.apply(l_t, l_u, l_v)) != null ? result : (short) 0;
        });
    }

    boolean removeIf(@NotNull LongLongShortTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongLongShortTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Long, ? super Long, ? super Short> filter) {
        return this.removeIf((long l_t, long l_u, short l_v) -> filter.test(l_t, l_u, l_v));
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
    @NotNull
    default Short setDefaultReturnValue(@Nullable Short newDefault) {
        return this.setDefaultReturnValue(newDefault != null ? newDefault.shortValue() : (short) 0);
    }

    @NotNull
    LongCollection firstKeyCollection();

    @NotNull
    LongCollection secondKeyCollection();

    @NotNull
    ShortCollection valueCollection();

    @NotNull
    EntrySetExt<LongLongShortPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Long, Long, Short>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Long, Long, Short> {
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
        default Short setValue(Short newValue) {
            return this.setValue(newValue != null ? newValue.shortValue() : (short) 0);
        }
    }
}
