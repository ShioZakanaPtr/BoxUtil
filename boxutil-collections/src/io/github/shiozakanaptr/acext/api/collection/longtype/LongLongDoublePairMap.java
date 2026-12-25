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
        if (keyA == null || !(keyA instanceof Long)) return null;
        if (keyB == null || !(keyB instanceof Long)) return null;
        return this.get(((Long) keyA).longValue(), ((Long) keyB).longValue());
    }

    double getOrDefault(long keyA, long keyB, double defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, double)
     */
    @Deprecated
    default Double getOrDefault(Object keyA, Object keyB, Double defaultValue) {
        if (keyA == null || !(keyA instanceof Long)) return defaultValue;
        if (keyB == null || !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(((Long) keyA).longValue(), ((Long) keyB).longValue(), defaultValue.doubleValue());
    }

    double put(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, double)
     */
    @Deprecated
    default Double put(Long keyA, Long keyB, Double value) {
        return this.put(keyA.longValue(), keyB.longValue(), value.doubleValue());
    }

    double putIfAbsent(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, double)
     */
    @Deprecated
    default Double putIfAbsent(Long keyA, Long keyB, Double value) {
        return this.putIfAbsent(keyA.longValue(), keyB.longValue(), value.doubleValue());
    }

    double getAndAdd(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, long, double)
     */
    @Deprecated
    default Double getAndAdd(Long keyA, Long keyB, Double value) {
        return this.getAndAdd(keyA.longValue(), keyB.longValue(), value.doubleValue());
    }

    double remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Double remove(Object keyA, Object keyB) {
        if (keyA == null || !(keyA instanceof Long)) return null;
        if (keyB == null || !(keyB instanceof Long)) return null;
        return this.remove(((Long) keyA).longValue(), ((Long) keyB).longValue());
    }

    boolean remove(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, double)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA == null || !(keyA instanceof Long)) return false;
        if (keyB == null || !(keyB instanceof Long)) return false;
        if (value == null || !(value instanceof Double)) return false;
        return this.remove(((Long) keyA).longValue(), ((Long) keyB).longValue(), ((Double) value).doubleValue());
    }

    double replace(long keyA, long keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, double)
     */
    @Deprecated
    default Double replace(Long keyA, Long keyB, Double value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.longValue(), keyB.longValue(), value.doubleValue());
    }

    boolean replace(long keyA, long keyB, double oldValue, double newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, double, double)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Double oldValue, Double newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.longValue(), keyB.longValue(), oldValue.doubleValue(), newValue.doubleValue());
    }

    double computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Double> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Double computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Double> mappingFunction) {
        return this.computeIfAbsent(keyA.longValue(), keyB.longValue(), (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    double computeIfPresent(long keyA, long keyB, @NotNull LongLongDoubleTeFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongDoubleTeFunction)
     */
    @Deprecated
    default Double computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Double, ? extends Double> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    double compute(long keyA, long keyB, @NotNull LongLongDoubleTeFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongDoubleTeFunction)
     */
    @Deprecated
    default Double compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Double, ? extends Double> remappingFunction) {
        return this.compute(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    double merge(long keyA, long keyB, double value, @NotNull DoubleDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, double, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double merge(Long keyA, Long keyB, @NotNull Double value, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        return this.merge(keyA.longValue(), keyB.longValue(), value.doubleValue(), (double l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double update(long keyA, long keyB, @NotNull DoubleUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, DoubleUnaryOperator)
     */
    @Deprecated
    default Double update(Long keyA, Long keyB, @NotNull Function<? super Double, ? extends Double> updateFunction) {
        return this.update(keyA.longValue(), keyB.longValue(), (double l_t) -> updateFunction.apply(l_t).doubleValue());
    }

    double remapping(long keyA, long keyB, @NotNull LongLongDoubleTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull DoubleDoubleBiFunction<? extends Double> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongDoubleTeFunction, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Double, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.longValue(), keyB.longValue(), (long l_t, long l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v), (double l_t, double l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(double)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Double)) return false;
        return this.containsValue(((Double) value).doubleValue());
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
        this.replaceAll((long l_t, long l_u, double l_v) -> function.apply(l_t, l_u, l_v).doubleValue());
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
        return this.setDefaultReturnValue(newDefault.doubleValue());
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
            return this.setValue(newValue.doubleValue());
        }
    }
}
