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
        if (keyA == null || !(keyA instanceof Long)) return null;
        if (keyB == null || !(keyB instanceof Long)) return null;
        return this.get(((Long) keyA).longValue(), ((Long) keyB).longValue());
    }

    float getOrDefault(long keyA, long keyB, float defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, float)
     */
    @Deprecated
    default Float getOrDefault(Object keyA, Object keyB, Float defaultValue) {
        if (keyA == null || !(keyA instanceof Long)) return defaultValue;
        if (keyB == null || !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(((Long) keyA).longValue(), ((Long) keyB).longValue(), defaultValue.floatValue());
    }

    float put(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, float)
     */
    @Deprecated
    default Float put(Long keyA, Long keyB, Float value) {
        return this.put(keyA.longValue(), keyB.longValue(), value.floatValue());
    }

    float putIfAbsent(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, float)
     */
    @Deprecated
    default Float putIfAbsent(Long keyA, Long keyB, Float value) {
        return this.putIfAbsent(keyA.longValue(), keyB.longValue(), value.floatValue());
    }

    float getAndAdd(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, long, float)
     */
    @Deprecated
    default Float getAndAdd(Long keyA, Long keyB, Float value) {
        return this.getAndAdd(keyA.longValue(), keyB.longValue(), value.floatValue());
    }

    float remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Float remove(Object keyA, Object keyB) {
        if (keyA == null || !(keyA instanceof Long)) return null;
        if (keyB == null || !(keyB instanceof Long)) return null;
        return this.remove(((Long) keyA).longValue(), ((Long) keyB).longValue());
    }

    boolean remove(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, float)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA == null || !(keyA instanceof Long)) return false;
        if (keyB == null || !(keyB instanceof Long)) return false;
        if (value == null || !(value instanceof Float)) return false;
        return this.remove(((Long) keyA).longValue(), ((Long) keyB).longValue(), ((Float) value).floatValue());
    }

    float replace(long keyA, long keyB, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, float)
     */
    @Deprecated
    default Float replace(Long keyA, Long keyB, Float value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.longValue(), keyB.longValue(), value.floatValue());
    }

    boolean replace(long keyA, long keyB, float oldValue, float newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, float, float)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Float oldValue, Float newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.longValue(), keyB.longValue(), oldValue.floatValue(), newValue.floatValue());
    }

    float computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Float> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Float computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Float> mappingFunction) {
        return this.computeIfAbsent(keyA.longValue(), keyB.longValue(), (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    float computeIfPresent(long keyA, long keyB, @NotNull LongLongFloatTeFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongFloatTeFunction)
     */
    @Deprecated
    default Float computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Float, ? extends Float> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, float l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    float compute(long keyA, long keyB, @NotNull LongLongFloatTeFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongFloatTeFunction)
     */
    @Deprecated
    default Float compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Float, ? extends Float> remappingFunction) {
        return this.compute(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, float l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    float merge(long keyA, long keyB, float value, @NotNull FloatFloatBiFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float merge(Long keyA, Long keyB, @NotNull Float value, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return this.merge(keyA.longValue(), keyB.longValue(), value.floatValue(), (float l_t, float l_u) -> remappingFunction.apply(l_t, l_u));
    }

    float update(long keyA, long keyB, @NotNull FloatUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, FloatUnaryOperator)
     */
    @Deprecated
    default Float update(Long keyA, Long keyB, @NotNull Function<? super Float, ? extends Float> updateFunction) {
        return this.update(keyA.longValue(), keyB.longValue(), (float l_t) -> updateFunction.apply(l_t).floatValue());
    }

    float remapping(long keyA, long keyB, @NotNull LongLongFloatTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull FloatFloatBiFunction<? extends Float> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongFloatTeFunction, FloatFloatBiFunction)
     */
    @Deprecated
    default Float remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Float, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, float l_v) -> remappingFunction.apply(l_t, l_u, l_v), (float l_t, float l_u) -> mergeFunction.apply(l_t, l_u));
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
        this.replaceAll((long l_t, long l_u, float l_v) -> function.apply(l_t, l_u, l_v).floatValue());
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
        return this.setDefaultReturnValue(newDefault.floatValue());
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
            return this.setValue(newValue.floatValue());
        }
    }
}
