package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface IntIntShortPairMap extends PairMap<Integer, Integer, Short> {
    short get(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int, int)
     */
    @Deprecated
    default Short get(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.get(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    short getOrDefault(int keyA, int keyB, short defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, int, short)
     */
    @Deprecated
    default Short getOrDefault(Object keyA, Object keyB, Short defaultValue) {
        if (!(keyA instanceof Integer)) return defaultValue;
        if (!(keyB instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), defaultValue.shortValue());
    }

    short put(int keyA, int keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, int, short)
     */
    @Deprecated
    default Short put(Integer keyA, Integer keyB, Short value) {
        return this.put(keyA.intValue(), keyB.intValue(), value.shortValue());
    }

    short putIfAbsent(int keyA, int keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, int, short)
     */
    @Deprecated
    default Short putIfAbsent(Integer keyA, Integer keyB, Short value) {
        return this.putIfAbsent(keyA.intValue(), keyB.intValue(), value.shortValue());
    }

    short getAndAdd(int keyA, int keyB, short delta);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, int, short)
     */
    @Deprecated
    default Short getAndAdd(Integer keyA, Integer keyB, Short delta) {
        return this.getAndAdd(keyA.intValue(), keyB.intValue(), delta.shortValue());
    }

    short remove(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int)
     */
    @Deprecated
    default Short remove(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    boolean remove(int keyA, int keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int, short)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (!(keyA instanceof Integer)) return false;
        if (!(keyB instanceof Integer)) return false;
        if (!(value instanceof Short)) return false;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), ((Short) value).shortValue());
    }

    short replace(int keyA, int keyB, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, short)
     */
    @Deprecated
    default Short replace(Integer keyA, Integer keyB, Short value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.intValue(), keyB.intValue(), value.shortValue());
    }

    boolean replace(int keyA, int keyB, short oldValue, short newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, short, short)
     */
    @Deprecated
    default boolean replace(Integer keyA, Integer keyB, Short oldValue, Short newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.intValue(), keyB.intValue(), oldValue.shortValue(), newValue.shortValue());
    }

    short computeIfAbsent(int keyA, int keyB, @NotNull IntIntBiFunction<? extends Short> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, int, IntIntBiFunction)
     */
    @Deprecated
    default Short computeIfAbsent(Integer keyA, Integer keyB, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Short> mappingFunction) {
        return this.computeIfAbsent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u) -> mappingFunction.apply(l_t, l_u));
    }

    short computeIfPresent(int keyA, int keyB, @NotNull IntIntShortTeFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, int, IntIntShortTeFunction)
     */
    @Deprecated
    default Short computeIfPresent(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Short, ? extends Short> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, short l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    short compute(int keyA, int keyB, @NotNull IntIntShortTeFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, int, IntIntShortTeFunction)
     */
    @Deprecated
    default Short compute(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Short, ? extends Short> remappingFunction) {
        return this.compute(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, short l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    short merge(int keyA, int keyB, short value, @NotNull ShortShortBiFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, int, short, ShortShortBiFunction)
     */
    @Deprecated
    default Short merge(Integer keyA, Integer keyB, @NotNull Short value, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> remappingFunction) {
        return this.merge(keyA.intValue(), keyB.intValue(), value.shortValue(), (short l_t, short l_u) -> remappingFunction.apply(l_t, l_u));
    }

    short update(int keyA, int keyB, @NotNull ShortUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, int, ShortUnaryOperator)
     */
    @Deprecated
    default Short update(Integer keyA, Integer keyB, @NotNull Function<? super Short, ? extends Short> updateFunction) {
        return this.update(keyA.intValue(), keyB.intValue(), (short l_t) -> updateFunction.apply(l_t).shortValue());
    }

    short remapping(int keyA, int keyB, @NotNull IntIntShortTeFunction<? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull ShortShortBiFunction<? extends Short> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, int, IntIntShortTeFunction, ShortShortBiFunction)
     */
    @Deprecated
    default Short remapping(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Short, ? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, short l_v) -> remappingFunction.apply(l_t, l_u, l_v), (short l_t, short l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(short)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (!(value instanceof Short)) return false;
        return this.containsValue(((Short) value).shortValue());
    }

    void forEach(@NotNull IntIntShortTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntIntShortTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Integer, ? super Integer, ? super Short> action) {
        this.forEach((int l_t, int l_u, short l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull IntIntShortTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntIntShortTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Integer, ? super Integer, ? super Short, ? extends Short> function) {
        this.replaceAll((int l_t, int l_u, short l_v) -> function.apply(l_t, l_u, l_v).shortValue());
    }

    boolean removeIf(@NotNull IntIntShortTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntIntShortTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Integer, ? super Integer, ? super Short> filter) {
        return this.removeIf((int l_t, int l_u, short l_v) -> filter.test(l_t, l_u, l_v));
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
        return this.setDefaultReturnValue(newDefault.shortValue());
    }

    @NotNull
    IntCollection firstKeyCollection();

    @NotNull
    IntCollection secondKeyCollection();

    @NotNull
    ShortCollection valueCollection();

    @NotNull
    EntrySetExt<IntIntShortPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Integer, Integer, Short>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Integer, Integer, Short> {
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
            return this.setValue(newValue.shortValue());
        }
    }
}
