package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface IntIntLongPairMap extends PairMap<Integer, Integer, Long> {
    long get(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int, int)
     */
    @Deprecated
    default Long get(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.get(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    long getOrDefault(int keyA, int keyB, long defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, int, long)
     */
    @Deprecated
    default Long getOrDefault(Object keyA, Object keyB, Long defaultValue) {
        if (!(keyA instanceof Integer)) return defaultValue;
        if (!(keyB instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), defaultValue.longValue());
    }

    long put(int keyA, int keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, int, long)
     */
    @Deprecated
    default Long put(Integer keyA, Integer keyB, Long value) {
        return this.put(keyA.intValue(), keyB.intValue(), value.longValue());
    }

    long putIfAbsent(int keyA, int keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, int, long)
     */
    @Deprecated
    default Long putIfAbsent(Integer keyA, Integer keyB, Long value) {
        return this.putIfAbsent(keyA.intValue(), keyB.intValue(), value.longValue());
    }

    long getAndAdd(int keyA, int keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, int, long)
     */
    @Deprecated
    default Long getAndAdd(Integer keyA, Integer keyB, Long value) {
        return this.getAndAdd(keyA.intValue(), keyB.intValue(), value.longValue());
    }

    long remove(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int)
     */
    @Deprecated
    default Long remove(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    boolean remove(int keyA, int keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int, long)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (!(keyA instanceof Integer)) return false;
        if (!(keyB instanceof Integer)) return false;
        if (!(value instanceof Long)) return false;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), ((Long) value).longValue());
    }

    long replace(int keyA, int keyB, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, long)
     */
    @Deprecated
    default Long replace(Integer keyA, Integer keyB, Long value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.intValue(), keyB.intValue(), value.longValue());
    }

    boolean replace(int keyA, int keyB, long oldValue, long newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, long, long)
     */
    @Deprecated
    default boolean replace(Integer keyA, Integer keyB, Long oldValue, Long newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.intValue(), keyB.intValue(), oldValue.longValue(), newValue.longValue());
    }

    long computeIfAbsent(int keyA, int keyB, @NotNull IntIntBiFunction<? extends Long> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, int, IntIntBiFunction)
     */
    @Deprecated
    default Long computeIfAbsent(Integer keyA, Integer keyB, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Long> mappingFunction) {
        return this.computeIfAbsent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u) -> mappingFunction.apply(l_t, l_u));
    }

    long computeIfPresent(int keyA, int keyB, @NotNull IntIntLongTeFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, int, IntIntLongTeFunction)
     */
    @Deprecated
    default Long computeIfPresent(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Long, ? extends Long> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    long compute(int keyA, int keyB, @NotNull IntIntLongTeFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, int, IntIntLongTeFunction)
     */
    @Deprecated
    default Long compute(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Long, ? extends Long> remappingFunction) {
        return this.compute(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    long merge(int keyA, int keyB, long value, @NotNull LongLongBiFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, int, long, LongLongBiFunction)
     */
    @Deprecated
    default Long merge(Integer keyA, Integer keyB, @NotNull Long value, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> remappingFunction) {
        return this.merge(keyA.intValue(), keyB.intValue(), value.longValue(), (long l_t, long l_u) -> remappingFunction.apply(l_t, l_u));
    }

    long update(int keyA, int keyB, @NotNull LongUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, int, LongUnaryOperator)
     */
    @Deprecated
    default Long update(Integer keyA, Integer keyB, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(keyA.intValue(), keyB.intValue(), (long l_t) -> updateFunction.apply(l_t).longValue());
    }

    long remapping(int keyA, int keyB, @NotNull IntIntLongTeFunction<? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull LongLongBiFunction<? extends Long> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, int, IntIntLongTeFunction, LongLongBiFunction)
     */
    @Deprecated
    default Long remapping(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Long, ? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull BiFunction<? super Long, ? super Long, ? extends Long> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, long l_v) -> remappingFunction.apply(l_t, l_u, l_v), (long l_t, long l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(long)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (!(value instanceof Long)) return false;
        return this.containsValue(((Long) value).longValue());
    }

    void forEach(@NotNull IntIntLongTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntIntLongTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Integer, ? super Integer, ? super Long> action) {
        this.forEach((int l_t, int l_u, long l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull IntIntLongTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntIntLongTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Integer, ? super Integer, ? super Long, ? extends Long> function) {
        this.replaceAll((int l_t, int l_u, long l_v) -> function.apply(l_t, l_u, l_v).longValue());
    }

    boolean removeIf(@NotNull IntIntLongTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntIntLongTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Integer, ? super Integer, ? super Long> filter) {
        return this.removeIf((int l_t, int l_u, long l_v) -> filter.test(l_t, l_u, l_v));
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
    IntCollection firstKeyCollection();

    @NotNull
    IntCollection secondKeyCollection();

    @NotNull
    LongCollection valueCollection();

    @NotNull
    EntrySetExt<IntIntLongPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Integer, Integer, Long>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Integer, Integer, Long> {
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
