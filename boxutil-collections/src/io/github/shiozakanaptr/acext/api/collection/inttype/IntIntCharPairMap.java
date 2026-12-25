package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
import io.github.shiozakanaptr.acext.util.function.chartype.*;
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
public interface IntIntCharPairMap extends PairMap<Integer, Integer, Character> {
    char get(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int, int)
     */
    @Deprecated
    default Character get(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.get(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    char getOrDefault(int keyA, int keyB, char defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, int, char)
     */
    @Deprecated
    default Character getOrDefault(Object keyA, Object keyB, Character defaultValue) {
        if (!(keyA instanceof Integer)) return defaultValue;
        if (!(keyB instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), defaultValue.charValue());
    }

    char put(int keyA, int keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, int, char)
     */
    @Deprecated
    default Character put(Integer keyA, Integer keyB, Character value) {
        return this.put(keyA.intValue(), keyB.intValue(), value.charValue());
    }

    char putIfAbsent(int keyA, int keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, int, char)
     */
    @Deprecated
    default Character putIfAbsent(Integer keyA, Integer keyB, Character value) {
        return this.putIfAbsent(keyA.intValue(), keyB.intValue(), value.charValue());
    }

    char getAndAdd(int keyA, int keyB, char delta);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, int, char)
     */
    @Deprecated
    default Character getAndAdd(Integer keyA, Integer keyB, Character delta) {
        return this.getAndAdd(keyA.intValue(), keyB.intValue(), delta.charValue());
    }

    char remove(int keyA, int keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int)
     */
    @Deprecated
    default Character remove(Object keyA, Object keyB) {
        if (!(keyA instanceof Integer)) return null;
        if (!(keyB instanceof Integer)) return null;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue());
    }

    boolean remove(int keyA, int keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, int, char)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (!(keyA instanceof Integer)) return false;
        if (!(keyB instanceof Integer)) return false;
        if (!(value instanceof Character)) return false;
        return this.remove(((Integer) keyA).intValue(), ((Integer) keyB).intValue(), ((Character) value).charValue());
    }

    char replace(int keyA, int keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, char)
     */
    @Deprecated
    default Character replace(Integer keyA, Integer keyB, Character value) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.replace(keyA.intValue(), keyB.intValue(), value.charValue());
    }

    boolean replace(int keyA, int keyB, char oldValue, char newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, char, char)
     */
    @Deprecated
    default boolean replace(Integer keyA, Integer keyB, Character oldValue, Character newValue) {
        if (keyA == null) return false;
        if (keyB == null) return false;
        if (oldValue == null) return false;
        return this.replace(keyA.intValue(), keyB.intValue(), oldValue.charValue(), newValue.charValue());
    }

    char computeIfAbsent(int keyA, int keyB, @NotNull IntIntBiFunction<? extends Character> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, int, IntIntBiFunction)
     */
    @Deprecated
    default Character computeIfAbsent(Integer keyA, Integer keyB, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Character> mappingFunction) {
        return this.computeIfAbsent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u) -> mappingFunction.apply(l_t, l_u));
    }

    char computeIfPresent(int keyA, int keyB, @NotNull IntIntCharTeFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, int, IntIntCharTeFunction)
     */
    @Deprecated
    default Character computeIfPresent(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Character, ? extends Character> remappingFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.computeIfPresent(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, char l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    char compute(int keyA, int keyB, @NotNull IntIntCharTeFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, int, IntIntCharTeFunction)
     */
    @Deprecated
    default Character compute(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Character, ? extends Character> remappingFunction) {
        return this.compute(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, char l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    char merge(int keyA, int keyB, char value, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, int, char, CharCharBiFunction)
     */
    @Deprecated
    default Character merge(Integer keyA, Integer keyB, @NotNull Character value, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return this.merge(keyA.intValue(), keyB.intValue(), value.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char update(int keyA, int keyB, @NotNull CharUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, int, CharUnaryOperator)
     */
    @Deprecated
    default Character update(Integer keyA, Integer keyB, @NotNull Function<? super Character, ? extends Character> updateFunction) {
        return this.update(keyA.intValue(), keyB.intValue(), (char l_t) -> updateFunction.apply(l_t).charValue());
    }

    char remapping(int keyA, int keyB, @NotNull IntIntCharTeFunction<? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull CharCharBiFunction<? extends Character> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, int, IntIntCharTeFunction, CharCharBiFunction)
     */
    @Deprecated
    default Character remapping(Integer keyA, Integer keyB, @NotNull TeFunction<? super Integer, ? super Integer, ? super Character, ? extends Pair<? extends Integer, ? extends Integer>> remappingFunction, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> mergeFunction) {
        if (keyA == null) return null;
        if (keyB == null) return null;
        return this.remapping(keyA.intValue(), keyB.intValue(), (int l_t, int l_u, char l_v) -> remappingFunction.apply(l_t, l_u, l_v), (char l_t, char l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(char)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (!(value instanceof Character)) return false;
        return this.containsValue(((Character) value).charValue());
    }

    void forEach(@NotNull IntIntCharTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntIntCharTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Integer, ? super Integer, ? super Character> action) {
        this.forEach((int l_t, int l_u, char l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull IntIntCharTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntIntCharTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Integer, ? super Integer, ? super Character, ? extends Character> function) {
        this.replaceAll((int l_t, int l_u, char l_v) -> function.apply(l_t, l_u, l_v).charValue());
    }

    boolean removeIf(@NotNull IntIntCharTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntIntCharTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Integer, ? super Integer, ? super Character> filter) {
        return this.removeIf((int l_t, int l_u, char l_v) -> filter.test(l_t, l_u, l_v));
    }

    char getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Character getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    char setDefaultReturnValue(char newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(char)
     */
    @Deprecated
    @NotNull
    default Character setDefaultReturnValue(@Nullable Character newDefault) {
        return this.setDefaultReturnValue(newDefault.charValue());
    }

    @NotNull
    IntCollection firstKeyCollection();

    @NotNull
    IntCollection secondKeyCollection();

    @NotNull
    CharCollection valueCollection();

    @NotNull
    EntrySetExt<IntIntCharPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Integer, Integer, Character>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Integer, Integer, Character> {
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

        char getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Character getValue() {
            return this.getValueRaw();
        }

        char setValue(char newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(char)
         */
        @Deprecated
        default Character setValue(Character newValue) {
            return this.setValue(newValue.charValue());
        }
    }
}
