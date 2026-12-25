package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface IntIntDoublePairMap extends PairMap<Integer, Integer, Double> {
    double get(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int, int)
     */
    @Deprecated
    default Double get(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.get(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    double getOrDefault(int keyA, int keyB, double defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, int, double)
     */
    @Deprecated
    default Double getOrDefault(Object keyA, Object keyB, Double defaultValue) {
        if (!(keyA instanceof Integer)) return defaultValue;
        if (!(keyB instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), defaultValue.doubleValue());
    }

    double put(int keyA, int keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, int, double)
     */
    @Deprecated
    default Double put(Integer keyA, Integer keyB, Double value) {
        return this.put(keyA.intValue(), keyB.intValue(), value.doubleValue());
    }

    double putIfAbsent(int keyA, int keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, int, double)
     */
    @Deprecated
    default Double putIfAbsent(Integer keyA, Integer keyB, Double value) {
        return this.putIfAbsent(keyA.intValue(), keyB.intValue(), value.doubleValue());
    }

    double getAndAdd(int keyA, int keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, int, double)
     */
    @Deprecated
    default Double getAndAdd(Integer keyA, Integer keyB, Double value) {
        return this.getAndAdd(keyA.intValue(), keyB.intValue(), value.doubleValue());
    }

    double remove(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int)
     */
    @Deprecated
    default Double remove(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    boolean remove(int keyA, int keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int, double)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (!(keyA instanceof Integer)) return false;
        if (!(keyB instanceof Integer)) return false;
        if (!(value instanceof Double)) return false;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), ((Double) value).doubleValue());
    }

    double replace(int keyA, int keyB, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, double)
     */
    @Deprecated
    default Double replace(Integer keyA, Integer keyB, Double value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.intValue(), keyB.intValue(), value.doubleValue());
    }

    boolean replace(int keyA, int keyB, double oldValue, double newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, double, double)
     */
    @Deprecated
    default boolean replace(Integer keyA, Integer keyB, Double oldValue, Double newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.intValue(), keyB.intValue(), oldValue.doubleValue(), newValue.doubleValue());
    }

    double computeIfAbsent(int keyA, int keyB, @NotNull IntIntBiFunction<? extends Double> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, int, IntIntBiFunction)
     */
    @Deprecated
    default Double computeIfAbsent(Integer keyA, Integer keyB, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Double> mappingFunction) {
        return this.computeIfAbsent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u) -> mappingFunction.apply(l_t, l_u));
    }

    double computeIfPresent(int keyA, int keyB, @NotNull IntIntDoubleTeFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, int, IntIntDoubleTeFunction)
     */
    @Deprecated
    default Double computeIfPresent(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Double, ? extends Double> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    double compute(int keyA, int keyB, @NotNull IntIntDoubleTeFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, int, IntIntDoubleTeFunction)
     */
    @Deprecated
    default Double compute(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Double, ? extends Double> remappingFunction) {
        return this.compute(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    double merge(int keyA, int keyB, double value, @NotNull DoubleDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, int, double, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double merge(Integer keyA, Integer keyB, @NotNull Double value, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        return this.merge(keyA.intValue(), keyB.intValue(), value.doubleValue(), (double l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double update(int keyA, int keyB, @NotNull DoubleUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, int, DoubleUnaryOperator)
     */
    @Deprecated
    default Double update(Integer keyA, Integer keyB, @NotNull Function<? super Double, ? extends Double> updateFunction) {
        return this.update(keyA.intValue(), keyB.intValue(), (double l_t) -> updateFunction.apply(l_t).doubleValue());
    }

    double remapping(int keyA, int keyB, @NotNull IntIntDoubleTeFunction<? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull DoubleDoubleBiFunction<? extends Double> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, int, IntIntDoubleTeFunction, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double remapping(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Double, ? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, double l_v) -> remappingFunction.apply(l_t, l_u, l_v), (double l_t, double l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(int fromA, int fromB, int toA, int toB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(int, int, int, int)
     */
    @Deprecated
    default boolean swapAt(Integer fromA, Integer fromB, Integer toA, Integer toB) {
        return this.swapAt(fromA.intValue(), fromB.intValue(), toA.intValue(), toB.intValue());
    }

    boolean containsKey(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(int, int)
     */
    @Deprecated
    default boolean containsKey(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return false;
        if (!(keyB instanceof Integer)) return false;
        return this.containsKey(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    boolean containsFirstKey(int keyA);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsFirstKey(int)
     */
    @Deprecated
    default boolean containsFirstKey(Object keyA) {
        if (!(keyA instanceof Integer)) return false;
        return this.containsFirstKey(((Integer) keyA).intValue());
    }

    boolean containsSecondKey(int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsSecondKey(int)
     */
    @Deprecated
    default boolean containsSecondKey(Object keyB) {
        if (!(keyB instanceof Integer)) return false;
        return this.containsSecondKey(((Integer) keyB).intValue());
    }

    boolean containsValue(double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(double)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (!(value instanceof Double)) return false;
        return this.containsValue(((Double) value).doubleValue());
    }

    void forEach(@NotNull IntIntDoubleTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntIntDoubleTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Integer, ? super Integer, ? super Double> action) {
        this.forEach((int l_t, int l_u, double l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull IntIntDoubleTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntIntDoubleTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Integer, ? super Integer, ? super Double, ? extends Double> function) {
        this.replaceAll((int l_t, int l_u, double l_v) -> function.apply(l_t, l_u, l_v).doubleValue());
    }

    boolean removeIf(@NotNull IntIntDoubleTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntIntDoubleTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Integer, ? super Integer, ? super Double> filter) {
        return this.removeIf((int l_t, int l_u, double l_v) -> filter.test(l_t, l_u, l_v));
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
    IntCollection firstKeyCollection();

    @NotNull
    IntCollection secondKeyCollection();

    @NotNull
    DoubleCollection valueCollection();

    @NotNull
    EntrySetExt<IntIntDoublePairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Integer, Integer, Double>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Integer, Integer, Double> {
        int getFirstKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getFirstKeyRaw()
         */
        @Deprecated
        Integer getFirstKey();

        int getSecondKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getSecondKeyRaw()
         */
        @Deprecated
        Integer getSecondKey();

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
