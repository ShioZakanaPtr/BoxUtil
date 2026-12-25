package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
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
public interface CharCharMap extends MapExt<Character, Character>, CharToCharFunction {
    default char applyAs(char key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(char)
     */
    @Deprecated
    default Character apply(Character key) {
        return this.get(key);
    }

    char get(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(char)
     */
    @Deprecated
    default Character get(Object key) {
        if (key == null || !(key instanceof Character)) return null;
        return this.get(((Character) key).charValue());
    }

    char getOrDefault(char key, char defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(char, char)
     */
    @Deprecated
    default Character getOrDefault(Object key, Character defaultValue) {
        if (key == null || !(key instanceof Character)) return defaultValue;
        return this.getOrDefault(((Character) key).charValue(), defaultValue.charValue());
    }

    char put(char key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(char, char)
     */
    @Deprecated
    default Character put(Character key, Character value) {
        return this.put(key.charValue(), value.charValue());
    }

    char putIfAbsent(char key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(char, char)
     */
    @Deprecated
    default Character putIfAbsent(Character key, Character value) {
        return this.putIfAbsent(key.charValue(), value.charValue());
    }

    char getAndAdd(char key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(char, char)
     */
    @Deprecated
    default Character getAndAdd(Character key, Character value) {
        return this.getAndAdd(key.charValue(), value.charValue());
    }

    char remove(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(char)
     */
    @Deprecated
    default Character remove(Object key) {
        if (key == null || !(key instanceof Character)) return null;
        return this.remove(((Character) key).charValue());
    }

    boolean remove(char key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(char, char)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Character)) return false;
        if (value == null || !(value instanceof Character)) return false;
        return this.remove(((Character) key).charValue(), ((Character) value).charValue());
    }

    char replace(char key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, char)
     */
    @Deprecated
    default Character replace(Character key, Character value) {
        if (key == null) return null;
        return this.replace(key.charValue(), value.charValue());
    }

    boolean replace(char key, char oldValue, char newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, char, char)
     */
    @Deprecated
    default boolean replace(Character key, Character oldValue, Character newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.charValue(), oldValue.charValue(), newValue.charValue());
    }

    char computeIfAbsent(char key, @NotNull CharFunction<? extends Character> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(char, CharFunction)
     */
    @Deprecated
    default Character computeIfAbsent(Character key, @NotNull Function<? super Character, ? extends Character> mappingFunction) {
        return this.computeIfAbsent(key.charValue(), (Character l_t) -> mappingFunction.apply(l_t));
    }

    char computeIfPresent(char key, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(char, CharCharBiFunction)
     */
    @Deprecated
    default Character computeIfPresent(Character key, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char compute(char key, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(char, CharCharBiFunction)
     */
    @Deprecated
    default Character compute(Character key, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return this.compute(key.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char merge(char key, char value, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(char, char, CharCharBiFunction)
     */
    @Deprecated
    default Character merge(Character key, @NotNull Character value, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return this.merge(key.charValue(), value.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char update(char key, @NotNull CharUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(char, CharUnaryOperator)
     */
    @Deprecated
    default Character update(Character key, @NotNull Function<? super Character, ? extends Character> updateFunction) {
        return this.update(key.charValue(), (char l_t) -> updateFunction.apply(l_t).charValue());
    }

    char remapping(char key, @NotNull CharCharBiFunction<? extends Character> remappingFunction, CharCharBiFunction<? extends Character> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(char, CharCharBiFunction, CharCharBiFunction)
     */
    @Deprecated
    default Character remapping(Character key, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u), (char l_t, char l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(char from, char to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(char, char)
     */
    @Deprecated
    default boolean swapAt(Character from, Character to) {
        return this.swapAt(from.charValue(), to.charValue());
    }

    boolean containsKey(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(char)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Character)) return false;
        return this.containsKey(((Character) key).charValue());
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

    void forEach(@NotNull CharCharBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(CharCharBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Character, ? super Character> action) {
        this.forEach((char l_t, char l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull CharCharBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(CharCharBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Character, ? super Character, ? extends Character> function) {
        this.replaceAll((char l_t, char l_u) -> function.apply(l_t, l_u).charValue());
    }

    boolean removeIf(@NotNull CharCharBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(CharCharBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Character, ? super Character> filter) {
        return this.removeIf((char l_t, char l_u) -> filter.test(l_t, l_u));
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
    CharSet keySet();

    @NotNull
    CharCollection values();

    @NotNull
    EntrySetExt<CharCharMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Character, Character>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Character, Character> {
        char getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Character getKey() {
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
