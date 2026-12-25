package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharCollection;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
import io.github.shiozakanaptr.acext.util.function.chartype.*;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.BiFunction;

/**
 * Type specialization interface.
 *
 * @see MapExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface IntCharMap extends MapExt<Integer, Character>, IntToCharFunction {
    default char applyAs(int key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Character apply(Integer key) {
        return this.get(key);
    }

    char get(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(int)
     */
    @Deprecated
    default Character get(Object key) {
        if (key == null || !(key instanceof Integer)) return null;
        return this.get(((Integer) key).intValue());
    }

    char getOrDefault(int key, char defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, char)
     */
    @Deprecated
    default Character getOrDefault(Object key, Character defaultValue) {
        if (key == null || !(key instanceof Integer)) return defaultValue;
        return this.getOrDefault(((Integer) key).intValue(), defaultValue.charValue());
    }

    char put(int key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, char)
     */
    @Deprecated
    default Character put(Integer key, Character value) {
        return this.put(key.intValue(), value.charValue());
    }

    char putIfAbsent(int key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, char)
     */
    @Deprecated
    default Character putIfAbsent(Integer key, Character value) {
        return this.putIfAbsent(key.intValue(), value.charValue());
    }

    char getAndAdd(int key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, char)
     */
    @Deprecated
    default Character getAndAdd(Integer key, Character value) {
        return this.getAndAdd(key.intValue(), value.charValue());
    }

    char remove(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int)
     */
    @Deprecated
    default Character remove(Object key) {
        if (key == null || !(key instanceof Integer)) return null;
        return this.remove(((Integer) key).intValue());
    }

    boolean remove(int key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, char)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Integer)) return false;
        if (value == null || !(value instanceof Character)) return false;
        return this.remove(((Integer) key).intValue(), ((Character) value).charValue());
    }

    char replace(int key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, char)
     */
    @Deprecated
    default Character replace(Integer key, Character value) {
        if (key == null) return null;
        return this.replace(key.intValue(), value.charValue());
    }

    boolean replace(int key, char oldValue, char newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, char, char)
     */
    @Deprecated
    default boolean replace(Integer key, Character oldValue, Character newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.intValue(), oldValue.charValue(), newValue.charValue());
    }

    char computeIfAbsent(int key, @NotNull IntFunction<? extends Character> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, IntFunction)
     */
    @Deprecated
    default Character computeIfAbsent(Integer key, @NotNull Function<? super Integer, ? extends Character> mappingFunction) {
        return this.computeIfAbsent(key.intValue(), (Integer l_t) -> mappingFunction.apply(l_t));
    }

    char computeIfPresent(int key, @NotNull IntCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, IntCharBiFunction)
     */
    @Deprecated
    default Character computeIfPresent(Integer key, @NotNull BiFunction<? super Integer, ? super Character, ? extends Character> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.intValue(), (int l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char compute(int key, @NotNull IntCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, IntCharBiFunction)
     */
    @Deprecated
    default Character compute(Integer key, @NotNull BiFunction<? super Integer, ? super Character, ? extends Character> remappingFunction) {
        return this.compute(key.intValue(), (int l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char merge(int key, char value, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, char, CharCharBiFunction)
     */
    @Deprecated
    default Character merge(Integer key, @NotNull Character value, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return this.merge(key.intValue(), value.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char update(int key, @NotNull CharUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, CharUnaryOperator)
     */
    @Deprecated
    default Character update(Integer key, @NotNull Function<? super Character, ? extends Character> updateFunction) {
        return this.update(key.intValue(), (char l_t) -> updateFunction.apply(l_t).charValue());
    }

    char remapping(int key, @NotNull IntCharBiFunction<? extends Integer> remappingFunction, CharCharBiFunction<? extends Character> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, IntCharBiFunction, CharCharBiFunction)
     */
    @Deprecated
    default Character remapping(Integer key, @NotNull BiFunction<? super Integer, ? super Character, ? extends Integer> remappingFunction, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.intValue(), (int l_t, char l_u) -> remappingFunction.apply(l_t, l_u), (char l_t, char l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(int from, int to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(int, int)
     */
    @Deprecated
    default boolean swapAt(Integer from, Integer to) {
        return this.swapAt(from.intValue(), to.intValue());
    }

    boolean containsKey(int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(int)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Integer)) return false;
        return this.containsKey(((Integer) key).intValue());
    }

    boolean containsValue(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(char)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Character)) return false;
        return this.containsValue(((Character) value).charValue());
    }

    void forEach(@NotNull IntCharBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntCharBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Integer, ? super Character> action) {
        this.forEach((int l_t, char l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull IntCharBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntCharBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Integer, ? super Character, ? extends Character> function) {
        this.replaceAll((int l_t, char l_u) -> function.apply(l_t, l_u).charValue());
    }

    boolean removeIf(@NotNull IntCharBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntCharBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Integer, ? super Character> filter) {
        return this.removeIf((int l_t, char l_u) -> filter.test(l_t, l_u));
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
    default Character setDefaultReturnValue(Character newDefault) {
        return this.setDefaultReturnValue(newDefault.charValue());
    }

    @NotNull
    IntSet keySet();

    @NotNull
    CharCollection values();

    @NotNull
    EntrySetExt<IntCharMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Integer, Character>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Integer, Character> {
        int getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Integer getKey() {
            return this.getKeyRaw();
        }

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
        default Character setValue(Character value) {
            return this.setValue(value.charValue());
        }
    }

}
