package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.objecttype.ObjCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
import io.github.shiozakanaptr.acext.util.function.objecttype.*;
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
public interface IntIntObjPairMap<V> extends PairMap<Integer, Integer, V> {
    V get(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int, int)
     */
    @Deprecated
    default V get(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.get(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    V getOrDefault(int keyA, int keyB, V defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, int, V)
     */
    @Deprecated
    default V getOrDefault(Object keyA, Object keyB, V defaultValue) {
        if (!(keyA instanceof Integer)) return defaultValue;
        if (!(keyB instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), defaultValue);
    }

    V put(int keyA, int keyB, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, int, V)
     */
    @Deprecated
    default V put(Integer keyA, Integer keyB, V value) {
        return this.put(keyA.intValue(), keyB.intValue(), value);
    }

    V putIfAbsent(int keyA, int keyB, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, int, V)
     */
    @Deprecated
    default V putIfAbsent(Integer keyA, Integer keyB, V value) {
        return this.putIfAbsent(keyA.intValue(), keyB.intValue(), value);
    }

    default V getAndAdd(int keyA, int keyB, V value) {
        return this.put(keyA, keyB, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, int, V)
     */
    @Deprecated
    default V getAndAdd(Integer keyA, Integer keyB, V value) {
        return this.getAndAdd(keyA.intValue(), keyB.intValue(), value);
    }

    V remove(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int)
     */
    @Deprecated
    default V remove(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    boolean remove(int keyA, int keyB, Object value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int, Object)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (!(keyA instanceof Integer)) return false;
        if (!(keyB instanceof Integer)) return false;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), value);
    }

    V replace(int keyA, int keyB, V value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, V)
     */
    @Deprecated
    default V replace(Integer keyA, Integer keyB, V value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.intValue(), keyB.intValue(), value);
    }

    boolean replace(int keyA, int keyB, V oldValue, V newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, V, V)
     */
    @Deprecated
    default boolean replace(Integer keyA, Integer keyB, V oldValue, V newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        return this.replace(keyA.intValue(), keyB.intValue(), oldValue, newValue);
    }

    V computeIfAbsent(int keyA, int keyB, @NotNull IntIntBiFunction<? extends V> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, int, IntIntBiFunction)
     */
    @Deprecated
    default V computeIfAbsent(Integer keyA, Integer keyB, @NotNull BiFunction<? super Integer, ? super Integer, ? extends V> mappingFunction) {
        return this.computeIfAbsent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u) -> mappingFunction.apply(l_t, l_u));
    }

    V computeIfPresent(int keyA, int keyB, @NotNull IntIntObjTeFunction<? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, int, IntIntObjTeFunction)
     */
    @Deprecated
    default V computeIfPresent(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super V, ? extends V> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, V l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    V compute(int keyA, int keyB, @NotNull IntIntObjTeFunction<? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, int, IntIntObjTeFunction)
     */
    @Deprecated
    default V compute(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super V, ? extends V> remappingFunction) {
        return this.compute(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, V l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    V merge(int keyA, int keyB, V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, int, V, BiFunction)
     */
    @Deprecated
    default V merge(Integer keyA, Integer keyB, @NotNull V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return this.merge(keyA.intValue(), keyB.intValue(), value, (V l_t, V l_u) -> remappingFunction.apply(l_t, l_u));
    }

    V update(int keyA, int keyB, @NotNull Function updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, int, Function)
     */
    @Deprecated
    default V update(Integer keyA, Integer keyB, @NotNull Function<? super V, ? extends V> updateFunction) {
        return this.update(keyA.intValue(), keyB.intValue(), (V l_t) -> updateFunction.apply(l_t));
    }

    V remapping(int keyA, int keyB, @NotNull IntIntObjTeFunction<? super V, ? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull BiFunction<? super V, ? super V, ? extends V> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, int, IntIntObjTeFunction, BiFunction)
     */
    @Deprecated
    default V remapping(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super V, ? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull BiFunction<? super V, ? super V, ? extends V> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, V l_v) -> remappingFunction.apply(l_t, l_u, l_v), (V l_t, V l_u) -> mergeFunction.apply(l_t, l_u));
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

    void forEach(@NotNull IntIntObjTeConsumer<? super V> action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntIntObjTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Integer, ? super Integer, ? super V> action) {
        this.forEach((int l_t, int l_u, V l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull IntIntObjTeFunction<? super V, ? extends V> function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntIntObjTeFunction)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Integer, ? super Integer, ? super V, ? extends V> function) {
        this.replaceAll((int l_t, int l_u, V l_v) -> function.apply(l_t, l_u, l_v));
    }

    boolean removeIf(@NotNull IntIntObjTePredicate<? super V> filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntIntObjTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Integer, ? super Integer, ? super V> filter) {
        return this.removeIf((int l_t, int l_u, V l_v) -> filter.test(l_t, l_u, l_v));
    }

    @NotNull
    IntCollection firstKeyCollection();

    @NotNull
    IntCollection secondKeyCollection();

    @NotNull
    ObjCollection<V> valueCollection();

    @NotNull
    EntrySetExt<IntIntObjPairMap.PairEntry<V>> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Integer, Integer, V>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry<V> extends PairMap.PairEntry<Integer, Integer, V> {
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
    }
}
