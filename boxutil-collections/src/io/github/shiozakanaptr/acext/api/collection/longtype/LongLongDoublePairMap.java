package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.doubletype.*;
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
public interface LongLongDoublePairMap extends PairMap<Long, Long, Double> {
    double get(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long, long)
     */
    @Deprecated
    default Double get(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.get(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    double getOrDefault(long keyA, long keyB, double defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, double)
     */
    @Deprecated
    default Double getOrDefault(Object keyA, Object keyB, Double defaultValue) {
        if (keyA != null && !(keyA instanceof Long)) return defaultValue;
        if (keyB != null && !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, defaultValue != null ? defaultValue.doubleValue() : (double) 0);
    }

    double put(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, double)
     */
    @Deprecated
    default Double put(Long keyA, Long keyB, Double value) {
        return this.put(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.doubleValue() : (double) 0);
    }

    double putIfAbsent(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, double)
     */
    @Deprecated
    default Double putIfAbsent(Long keyA, Long keyB, Double value) {
        return this.putIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.doubleValue() : (double) 0);
    }

    double remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Double remove(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    boolean remove(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, double)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA != null && !(keyA instanceof Long)) return false;
        if (keyB != null && !(keyB instanceof Long)) return false;
        if (value != null && !(value instanceof Double)) return false;
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, value != null ? ((Double) value).doubleValue() : (double) 0);
    }

    double replace(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, double)
     */
    @Deprecated
    default Double replace(Long keyA, Long keyB, Double value) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.doubleValue() : (double) 0);
    }

    boolean replace(long keyA, long keyB, double oldValue, double newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, double, double)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Double oldValue, Double newValue) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, oldValue != null ? oldValue.doubleValue() : (double) 0, newValue != null ? newValue.doubleValue() : (double) 0);
    }

    double computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Double> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Double computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Double> mappingFunction) {
        return this.computeIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    double computeIfPresent(long keyA, long keyB, @NotNull LongLongDoubleTeFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongDoubleTeFunction)
     */
    @Deprecated
    default Double computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Double, ? extends Double> remappingFunction) {
        return this.computeIfPresent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    double compute(long keyA, long keyB, @NotNull LongLongDoubleTeFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongDoubleTeFunction)
     */
    @Deprecated
    default Double compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Double, ? extends Double> remappingFunction) {
        return this.compute(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    double merge(long keyA, long keyB, double value, @NotNull DoubleDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, double, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double merge(Long keyA, Long keyB, @NotNull Double value, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        return this.merge(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value.doubleValue(), (double l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double update(long keyA, long keyB, @NotNull DoubleUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, DoubleUnaryOperator)
     */
    @Deprecated
    default Double update(Long keyA, Long keyB, @NotNull Function<? super Double, ? extends Double> updateFunction) {
        return this.update(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (double l_t) -> {
            final Double result;
            return (result = updateFunction.apply(l_t)) != null ? result : (double) 0;
        });
    }

    double remapping(long keyA, long keyB, @NotNull LongLongDoubleTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull DoubleDoubleBiFunction<? extends Double> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongDoubleTeFunction, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Double, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> mergeFunction) {
        return this.remapping(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v), (double l_t, double l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(double)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value != null && !(value instanceof Double)) return false;
        return this.containsValue(value != null ? ((Double) value).doubleValue() : (double) 0);
    }

    void forEach(@NotNull LongLongDoubleTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongLongDoubleTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Long, ? super Long, ? super Double> action) {
        this.forEach((long l_t, long l_u, double l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull LongLongDoubleTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongLongDoubleTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Long, ? super Long, ? super Double, ? extends Double> function) {
        this.replaceAll((long l_t, long l_u, double l_v) -> {
            final Double result;
            return (result = function.apply(l_t, l_u, l_v)) != null ? result : (double) 0;
        });
    }

    boolean removeIf(@NotNull LongLongDoubleTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongLongDoubleTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Long, ? super Long, ? super Double> filter) {
        return this.removeIf((long l_t, long l_u, double l_v) -> filter.test(l_t, l_u, l_v));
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
    @NotNull
    default Double setDefaultReturnValue(@Nullable Double newDefault) {
        return this.setDefaultReturnValue(newDefault != null ? newDefault.doubleValue() : (double) 0);
    }

    @NotNull
    LongCollection firstKeyCollection();

    @NotNull
    LongCollection secondKeyCollection();

    @NotNull
    DoubleCollection valueCollection();

    @NotNull
    EntrySetExt<LongLongDoublePairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Long, Long, Double>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Long, Long, Double> {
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
        default Double setValue(Double newValue) {
            return this.setValue(newValue != null ? newValue.doubleValue() : (double) 0);
        }
    }
}
