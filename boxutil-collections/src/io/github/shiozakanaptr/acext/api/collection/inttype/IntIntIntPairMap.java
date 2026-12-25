package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface IntIntIntPairMap extends PairMap<Integer, Integer, Integer> {
    int get(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int, int)
     */
    @Deprecated
    default Integer get(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.get(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    int getOrDefault(int keyA, int keyB, int defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, int, int)
     */
    @Deprecated
    default Integer getOrDefault(Object keyA, Object keyB, Integer defaultValue) {
        if (!(keyA instanceof Integer)) return defaultValue;
        if (!(keyB instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), defaultValue.intValue());
    }

    int put(int keyA, int keyB, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, int, int)
     */
    @Deprecated
    default Integer put(Integer keyA, Integer keyB, Integer value) {
        return this.put(keyA.intValue(), keyB.intValue(), value.intValue());
    }

    int putIfAbsent(int keyA, int keyB, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, int, int)
     */
    @Deprecated
    default Integer putIfAbsent(Integer keyA, Integer keyB, Integer value) {
        return this.putIfAbsent(keyA.intValue(), keyB.intValue(), value.intValue());
    }

    int getAndAdd(int keyA, int keyB, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, int, int)
     */
    @Deprecated
    default Integer getAndAdd(Integer keyA, Integer keyB, Integer value) {
        return this.getAndAdd(keyA.intValue(), keyB.intValue(), value.intValue());
    }

    int remove(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int)
     */
    @Deprecated
    default Integer remove(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    boolean remove(int keyA, int keyB, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int, int)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (!(keyA instanceof Integer)) return false;
        if (!(keyB instanceof Integer)) return false;
        if (!(value instanceof Integer)) return false;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), ((Integer) value).intValue());
    }

    int replace(int keyA, int keyB, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, int)
     */
    @Deprecated
    default Integer replace(Integer keyA, Integer keyB, Integer value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.intValue(), keyB.intValue(), value.intValue());
    }

    boolean replace(int keyA, int keyB, int oldValue, int newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, int, int)
     */
    @Deprecated
    default boolean replace(Integer keyA, Integer keyB, Integer oldValue, Integer newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.intValue(), keyB.intValue(), oldValue.intValue(), newValue.intValue());
    }

    int computeIfAbsent(int keyA, int keyB, @NotNull IntIntBiFunction<? extends Integer> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, int, IntIntBiFunction)
     */
    @Deprecated
    default Integer computeIfAbsent(Integer keyA, Integer keyB, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> mappingFunction) {
        return this.computeIfAbsent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u) -> mappingFunction.apply(l_t, l_u));
    }

    int computeIfPresent(int keyA, int keyB, @NotNull IntIntIntTeFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, int, IntIntIntTeFunction)
     */
    @Deprecated
    default Integer computeIfPresent(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, int l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    int compute(int keyA, int keyB, @NotNull IntIntIntTeFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, int, IntIntIntTeFunction)
     */
    @Deprecated
    default Integer compute(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return this.compute(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, int l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    int merge(int keyA, int keyB, int value, @NotNull IntIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, int, int, IntIntBiFunction)
     */
    @Deprecated
    default Integer merge(Integer keyA, Integer keyB, @NotNull Integer value, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return this.merge(keyA.intValue(), keyB.intValue(), value.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int update(int keyA, int keyB, @NotNull IntUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, int, IntUnaryOperator)
     */
    @Deprecated
    default Integer update(Integer keyA, Integer keyB, @NotNull Function<? super Integer, ? extends Integer> updateFunction) {
        return this.update(keyA.intValue(), keyB.intValue(), (int l_t) -> updateFunction.apply(l_t).intValue());
    }

    int remapping(int keyA, int keyB, @NotNull IntIntIntTeFunction<? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull IntIntBiFunction<? extends Integer> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, int, IntIntIntTeFunction, IntIntBiFunction)
     */
    @Deprecated
    default Integer remapping(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Integer, ? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, int l_v) -> remappingFunction.apply(l_t, l_u, l_v), (int l_t, int l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(int)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (!(value instanceof Integer)) return false;
        return this.containsValue(((Integer) value).intValue());
    }

    void forEach(@NotNull IntIntIntTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntIntIntTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Integer, ? super Integer, ? super Integer> action) {
        this.forEach((int l_t, int l_u, int l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull IntIntIntTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntIntIntTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Integer, ? super Integer, ? super Integer, ? extends Integer> function) {
        this.replaceAll((int l_t, int l_u, int l_v) -> function.apply(l_t, l_u, l_v).intValue());
    }

    boolean removeIf(@NotNull IntIntIntTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntIntIntTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Integer, ? super Integer, ? super Integer> filter) {
        return this.removeIf((int l_t, int l_u, int l_v) -> filter.test(l_t, l_u, l_v));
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
    @NotNull
    default Integer setDefaultReturnValue(@Nullable Integer newDefault) {
        return this.setDefaultReturnValue(newDefault.intValue());
    }

    @NotNull
    IntCollection firstKeyCollection();

    @NotNull
    IntCollection secondKeyCollection();

    @NotNull
    IntCollection valueCollection();

    @NotNull
    EntrySetExt<IntIntIntPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Integer, Integer, Integer>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Integer, Integer, Integer> {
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
        default Integer setValue(Integer newValue) {
            return this.setValue(newValue.intValue());
        }
    }
}
