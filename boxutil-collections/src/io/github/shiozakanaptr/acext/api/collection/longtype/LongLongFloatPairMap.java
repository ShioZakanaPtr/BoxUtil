package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.floattype.*;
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
public interface LongLongFloatPairMap extends PairMap<Long, Long, Float> {
    float get(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long, long)
     */
    @Deprecated
    default Float get(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.get(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    float getOrDefault(long keyA, long keyB, float defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, float)
     */
    @Deprecated
    default Float getOrDefault(Object keyA, Object keyB, Float defaultValue) {
        if (keyA != null && !(keyA instanceof Long)) return defaultValue;
        if (keyB != null && !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, defaultValue != null ? defaultValue.floatValue() : (float) 0);
    }

    float put(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, float)
     */
    @Deprecated
    default Float put(Long keyA, Long keyB, Float value) {
        return this.put(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.floatValue() : (float) 0);
    }

    float putIfAbsent(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, float)
     */
    @Deprecated
    default Float putIfAbsent(Long keyA, Long keyB, Float value) {
        return this.putIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.floatValue() : (float) 0);
    }

    float remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Float remove(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    boolean remove(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, float)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA != null && !(keyA instanceof Long)) return false;
        if (keyB != null && !(keyB instanceof Long)) return false;
        if (value != null && !(value instanceof Float)) return false;
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, value != null ? ((Float) value).floatValue() : (float) 0);
    }

    float replace(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, float)
     */
    @Deprecated
    default Float replace(Long keyA, Long keyB, Float value) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.floatValue() : (float) 0);
    }

    boolean replace(long keyA, long keyB, float oldValue, float newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, float, float)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Float oldValue, Float newValue) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, oldValue != null ? oldValue.floatValue() : (float) 0, newValue != null ? newValue.floatValue() : (float) 0);
    }

    float computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Float> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Float computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Float> mappingFunction) {
        return this.computeIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    float computeIfPresent(long keyA, long keyB, @NotNull LongLongFloatTeFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongFloatTeFunction)
     */
    @Deprecated
    default Float computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Float, ? extends Float> remappingFunction) {
        return this.computeIfPresent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, float l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    float compute(long keyA, long keyB, @NotNull LongLongFloatTeFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongFloatTeFunction)
     */
    @Deprecated
    default Float compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Float, ? extends Float> remappingFunction) {
        return this.compute(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, float l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    float merge(long keyA, long keyB, float value, @NotNull FloatFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float merge(Long keyA, Long keyB, @NotNull Float value, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return this.merge(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value.floatValue(), (float l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float update(long keyA, long keyB, @NotNull FloatUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, FloatUnaryOperator)
     */
    @Deprecated
    default Float update(Long keyA, Long keyB, @NotNull Function<? super Float, ? extends Float> updateFunction) {
        return this.update(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (float l_t) -> {
            final Float result;
            return (result = updateFunction.apply(l_t)) != null ? result : (float) 0;
        });
    }

    float remapping(long keyA, long keyB, @NotNull LongLongFloatTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull FloatFloatBiFunction<? extends Float> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongFloatTeFunction, FloatFloatBiFunction)
     */
    @Deprecated
    default Float remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Float, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> mergeFunction) {
        return this.remapping(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, float l_v) -> remappingFunction.apply(l_t, l_u, l_v), (float l_t, float l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(float)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value != null && !(value instanceof Float)) return false;
        return this.containsValue(value != null ? ((Float) value).floatValue() : (float) 0);
    }

    void forEach(@NotNull LongLongFloatTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongLongFloatTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Long, ? super Long, ? super Float> action) {
        this.forEach((long l_t, long l_u, float l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull LongLongFloatTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongLongFloatTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Long, ? super Long, ? super Float, ? extends Float> function) {
        this.replaceAll((long l_t, long l_u, float l_v) -> {
            final Float result;
            return (result = function.apply(l_t, l_u, l_v)) != null ? result : (float) 0;
        });
    }

    boolean removeIf(@NotNull LongLongFloatTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongLongFloatTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Long, ? super Long, ? super Float> filter) {
        return this.removeIf((long l_t, long l_u, float l_v) -> filter.test(l_t, l_u, l_v));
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
    @NotNull
    default Float setDefaultReturnValue(@Nullable Float newDefault) {
        return this.setDefaultReturnValue(newDefault != null ? newDefault.floatValue() : (float) 0);
    }

    @NotNull
    LongCollection firstKeyCollection();

    @NotNull
    LongCollection secondKeyCollection();

    @NotNull
    FloatCollection valueCollection();

    @NotNull
    EntrySetExt<LongLongFloatPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Long, Long, Float>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Long, Long, Float> {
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
        default Float setValue(Float newValue) {
            return this.setValue(newValue != null ? newValue.floatValue() : (float) 0);
        }
    }
}
