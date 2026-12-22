package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.PairMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharCollection;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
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
public interface LongLongCharPairMap extends PairMap<Long, Long, Character> {
    char get(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(long, long)
     */
    @Deprecated
    default Character get(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.get(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    char getOrDefault(long keyA, long keyB, char defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, long, char)
     */
    @Deprecated
    default Character getOrDefault(Object keyA, Object keyB, Character defaultValue) {
        if (keyA != null && !(keyA instanceof Long)) return defaultValue;
        if (keyB != null && !(keyB instanceof Long)) return defaultValue;
        return this.getOrDefault(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, defaultValue != null ? defaultValue.charValue() : (char) 0);
    }

    char put(long keyA, long keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, long, char)
     */
    @Deprecated
    default Character put(Long keyA, Long keyB, Character value) {
        return this.put(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.charValue() : (char) 0);
    }

    char putIfAbsent(long keyA, long keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, long, char)
     */
    @Deprecated
    default Character putIfAbsent(Long keyA, Long keyB, Character value) {
        return this.putIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.charValue() : (char) 0);
    }

    char remove(long keyA, long keyB);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long)
     */
    @Deprecated
    default Character remove(Object keyA, Object keyB) {
        if (keyA != null && !(keyA instanceof Long)) return this.getDefaultReturnValueRaw();
        if (keyB != null && !(keyB instanceof Long)) return this.getDefaultReturnValueRaw();
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0);
    }

    boolean remove(long keyA, long keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, long, char)
     */
    @Deprecated
    default boolean remove(Object keyA, Object keyB, Object value) {
        if (keyA != null && !(keyA instanceof Long)) return false;
        if (keyB != null && !(keyB instanceof Long)) return false;
        if (value != null && !(value instanceof Character)) return false;
        return this.remove(keyA != null ? ((Long) keyA).longValue() : (long) 0, keyB != null ? ((Long) keyB).longValue() : (long) 0, value != null ? ((Character) value).charValue() : (char) 0);
    }

    char replace(long keyA, long keyB, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, char)
     */
    @Deprecated
    default Character replace(Long keyA, Long keyB, Character value) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value != null ? value.charValue() : (char) 0);
    }

    boolean replace(long keyA, long keyB, char oldValue, char newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, long, char, char)
     */
    @Deprecated
    default boolean replace(Long keyA, Long keyB, Character oldValue, Character newValue) {
        return this.replace(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, oldValue != null ? oldValue.charValue() : (char) 0, newValue != null ? newValue.charValue() : (char) 0);
    }

    char computeIfAbsent(long keyA, long keyB, @NotNull LongLongBiFunction<? extends Character> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, long, LongLongBiFunction)
     */
    @Deprecated
    default Character computeIfAbsent(Long keyA, Long keyB, @NotNull BiFunction<? super Long, ? super Long, ? extends Character> mappingFunction) {
        return this.computeIfAbsent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u) -> mappingFunction.apply(l_t, l_u));
    }

    char computeIfPresent(long keyA, long keyB, @NotNull LongLongCharTeFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, long, LongLongCharTeFunction)
     */
    @Deprecated
    default Character computeIfPresent(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Character, ? extends Character> remappingFunction) {
        return this.computeIfPresent(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, char l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    char compute(long keyA, long keyB, @NotNull LongLongCharTeFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, long, LongLongCharTeFunction)
     */
    @Deprecated
    default Character compute(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Character, ? extends Character> remappingFunction) {
        return this.compute(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, char l_v) -> remappingFunction.apply(l_t, l_u, l_v));
    }

    char merge(long keyA, long keyB, char value, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, long, char, CharCharBiFunction)
     */
    @Deprecated
    default Character merge(Long keyA, Long keyB, @NotNull Character value, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return this.merge(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, value.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char update(long keyA, long keyB, @NotNull CharUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, long, CharUnaryOperator)
     */
    @Deprecated
    default Character update(Long keyA, Long keyB, @NotNull Function<? super Character, ? extends Character> updateFunction) {
        return this.update(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (char l_t) -> {
            final Character result;
            return (result = updateFunction.apply(l_t)) != null ? result : (char) 0;
        });
    }

    char remapping(long keyA, long keyB, @NotNull LongLongCharTeFunction<? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull CharCharBiFunction<? extends Character> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, long, LongLongCharTeFunction, CharCharBiFunction)
     */
    @Deprecated
    default Character remapping(Long keyA, Long keyB, @NotNull TeFunction<? super Long, ? super Long, ? super Character, ? extends Pair<? extends Long, ? extends Long>> remappingFunction, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> mergeFunction) {
        return this.remapping(keyA != null ? keyA.longValue() : (long) 0, keyB != null ? keyB.longValue() : (long) 0, (long l_t, long l_u, char l_v) -> remappingFunction.apply(l_t, l_u, l_v), (char l_t, char l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(char)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value != null && !(value instanceof Character)) return false;
        return this.containsValue(value != null ? ((Character) value).charValue() : (char) 0);
    }

    void forEach(@NotNull LongLongCharTeConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongLongCharTeConsumer)
     */
    @Deprecated
    default void forEach(@NotNull TeConsumer<? super Long, ? super Long, ? super Character> action) {
        this.forEach((long l_t, long l_u, char l_v) -> action.accept(l_t, l_u, l_v));
    }

    void replaceAll(@NotNull LongLongCharTeOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongLongCharTeOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull TeFunction<? super Long, ? super Long, ? super Character, ? extends Character> function) {
        this.replaceAll((long l_t, long l_u, char l_v) -> {
            final Character result;
            return (result = function.apply(l_t, l_u, l_v)) != null ? result : (char) 0;
        });
    }

    boolean removeIf(@NotNull LongLongCharTePredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongLongCharTePredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull TePredicate<? super Long, ? super Long, ? super Character> filter) {
        return this.removeIf((long l_t, long l_u, char l_v) -> filter.test(l_t, l_u, l_v));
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
        return this.setDefaultReturnValue(newDefault != null ? newDefault.charValue() : (char) 0);
    }

    @NotNull
    LongCollection firstKeyCollection();

    @NotNull
    LongCollection secondKeyCollection();

    @NotNull
    CharCollection valueCollection();

    @NotNull
    EntrySetExt<LongLongCharPairMap.PairEntry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<PairMap.PairEntry<Long, Long, Character>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface PairEntry extends PairMap.PairEntry<Long, Long, Character> {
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
            return this.setValue(newValue != null ? newValue.charValue() : (char) 0);
        }
    }
}
