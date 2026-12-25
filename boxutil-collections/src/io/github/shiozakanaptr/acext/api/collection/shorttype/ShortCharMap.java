package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharCollection;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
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
public interface ShortCharMap extends MapExt<Short, Character>, ShortToCharFunction {
    default char applyAs(short key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(short)
     */
    @Deprecated
    default Character apply(Short key) {
        return this.get(key);
    }

    char get(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(short)
     */
    @Deprecated
    default Character get(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.get(((Short) key).shortValue());
    }

    char getOrDefault(short key, char defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(short, char)
     */
    @Deprecated
    default Character getOrDefault(Object key, Character defaultValue) {
        if (key == null || !(key instanceof Short)) return defaultValue;
        return this.getOrDefault(((Short) key).shortValue(), defaultValue.charValue());
    }

    char put(short key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, char)
     */
    @Deprecated
    default Character put(Short key, Character value) {
        return this.put(key.shortValue(), value.charValue());
    }

    char putIfAbsent(short key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(short, char)
     */
    @Deprecated
    default Character putIfAbsent(Short key, Character value) {
        return this.putIfAbsent(key.shortValue(), value.charValue());
    }

    char getAndAdd(short key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(short, char)
     */
    @Deprecated
    default Character getAndAdd(Short key, Character value) {
        return this.getAndAdd(key.shortValue(), value.charValue());
    }

    char remove(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short)
     */
    @Deprecated
    default Character remove(Object key) {
        if (key == null || !(key instanceof Short)) return null;
        return this.remove(((Short) key).shortValue());
    }

    boolean remove(short key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(short, char)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Short)) return false;
        if (value == null || !(value instanceof Character)) return false;
        return this.remove(((Short) key).shortValue(), ((Character) value).charValue());
    }

    char replace(short key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, char)
     */
    @Deprecated
    default Character replace(Short key, Character value) {
        if (key == null) return null;
        return this.replace(key.shortValue(), value.charValue());
    }

    boolean replace(short key, char oldValue, char newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(short, char, char)
     */
    @Deprecated
    default boolean replace(Short key, Character oldValue, Character newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.shortValue(), oldValue.charValue(), newValue.charValue());
    }

    char computeIfAbsent(short key, @NotNull ShortFunction<? extends Character> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(short, ShortFunction)
     */
    @Deprecated
    default Character computeIfAbsent(Short key, @NotNull Function<? super Short, ? extends Character> mappingFunction) {
        return this.computeIfAbsent(key.shortValue(), (Short l_t) -> mappingFunction.apply(l_t));
    }

    char computeIfPresent(short key, @NotNull ShortCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(short, ShortCharBiFunction)
     */
    @Deprecated
    default Character computeIfPresent(Short key, @NotNull BiFunction<? super Short, ? super Character, ? extends Character> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.shortValue(), (short l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char compute(short key, @NotNull ShortCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(short, ShortCharBiFunction)
     */
    @Deprecated
    default Character compute(Short key, @NotNull BiFunction<? super Short, ? super Character, ? extends Character> remappingFunction) {
        return this.compute(key.shortValue(), (short l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char merge(short key, char value, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(short, char, CharCharBiFunction)
     */
    @Deprecated
    default Character merge(Short key, @NotNull Character value, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return this.merge(key.shortValue(), value.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char update(short key, @NotNull CharUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(short, CharUnaryOperator)
     */
    @Deprecated
    default Character update(Short key, @NotNull Function<? super Character, ? extends Character> updateFunction) {
        return this.update(key.shortValue(), (char l_t) -> updateFunction.apply(l_t).charValue());
    }

    char remapping(short key, @NotNull ShortCharBiFunction<? extends Short> remappingFunction, CharCharBiFunction<? extends Character> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortCharBiFunction, CharCharBiFunction)
     */
    @Deprecated
    default Character remapping(Short key, @NotNull BiFunction<? super Short, ? super Character, ? extends Short> remappingFunction, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.shortValue(), (short l_t, char l_u) -> remappingFunction.apply(l_t, l_u), (char l_t, char l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(short from, short to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(short, short)
     */
    @Deprecated
    default boolean swapAt(Short from, Short to) {
        return this.swapAt(from.shortValue(), to.shortValue());
    }

    boolean containsKey(short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(short)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Short)) return false;
        return this.containsKey(((Short) key).shortValue());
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

    void forEach(@NotNull ShortCharBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ShortCharBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Short, ? super Character> action) {
        this.forEach((short l_t, char l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ShortCharBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ShortCharBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Short, ? super Character, ? extends Character> function) {
        this.replaceAll((short l_t, char l_u) -> function.apply(l_t, l_u).charValue());
    }

    boolean removeIf(@NotNull ShortCharBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ShortCharBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Short, ? super Character> filter) {
        return this.removeIf((short l_t, char l_u) -> filter.test(l_t, l_u));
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
    ShortSet keySet();

    @NotNull
    CharCollection values();

    @NotNull
    EntrySetExt<ShortCharMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Short, Character>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Short, Character> {
        short getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Short getKey() {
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
