package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntCollection;
import io.github.shiozakanaptr.acext.util.function.chartype.*;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface CharIntMap extends MapExt<Character, Integer>, CharToIntFunction {
    default int applyAs(char key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(char)
     */
    @Deprecated
    default Integer apply(Character key) {
        return this.get(key);
    }

    int get(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(char)
     */
    @Deprecated
    default Integer get(Object key) {
        if (key == null || !(key instanceof Character)) return null;
        return this.get(((Character) key).charValue());
    }

    int getOrDefault(char key, int defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(char, int)
     */
    @Deprecated
    default Integer getOrDefault(Object key, Integer defaultValue) {
        if (key == null || !(key instanceof Character)) return defaultValue;
        return this.getOrDefault(((Character) key).charValue(), defaultValue.intValue());
    }

    int put(char key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(char, int)
     */
    @Deprecated
    default Integer put(Character key, Integer value) {
        return this.put(key.charValue(), value.intValue());
    }

    int putIfAbsent(char key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(char, int)
     */
    @Deprecated
    default Integer putIfAbsent(Character key, Integer value) {
        return this.putIfAbsent(key.charValue(), value.intValue());
    }

    int getAndAdd(char key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(char, int)
     */
    @Deprecated
    default Integer getAndAdd(Character key, Integer value) {
        return this.getAndAdd(key.charValue(), value.intValue());
    }

    int remove(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(char)
     */
    @Deprecated
    default Integer remove(Object key) {
        if (key == null || !(key instanceof Character)) return null;
        return this.remove(((Character) key).charValue());
    }

    boolean remove(char key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(char, int)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Character)) return false;
        if (value == null || !(value instanceof Integer)) return false;
        return this.remove(((Character) key).charValue(), ((Integer) value).intValue());
    }

    int replace(char key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, int)
     */
    @Deprecated
    default Integer replace(Character key, Integer value) {
        if (key == null) return null;
        return this.replace(key.charValue(), value.intValue());
    }

    boolean replace(char key, int oldValue, int newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, int, int)
     */
    @Deprecated
    default boolean replace(Character key, Integer oldValue, Integer newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.charValue(), oldValue.intValue(), newValue.intValue());
    }

    int computeIfAbsent(char key, @NotNull CharFunction<? extends Integer> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(char, CharFunction)
     */
    @Deprecated
    default Integer computeIfAbsent(Character key, @NotNull Function<? super Character, ? extends Integer> mappingFunction) {
        return this.computeIfAbsent(key.charValue(), (Character l_t) -> mappingFunction.apply(l_t));
    }

    int computeIfPresent(char key, @NotNull CharIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(char, CharIntBiFunction)
     */
    @Deprecated
    default Integer computeIfPresent(Character key, @NotNull BiFunction<? super Character, ? super Integer, ? extends Integer> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.charValue(), (char l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int compute(char key, @NotNull CharIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(char, CharIntBiFunction)
     */
    @Deprecated
    default Integer compute(Character key, @NotNull BiFunction<? super Character, ? super Integer, ? extends Integer> remappingFunction) {
        return this.compute(key.charValue(), (char l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int merge(char key, int value, @NotNull IntIntBiFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(char, int, IntIntBiFunction)
     */
    @Deprecated
    default Integer merge(Character key, @NotNull Integer value, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return this.merge(key.charValue(), value.intValue(), (int l_t, int l_u) -> remappingFunction.apply(l_t, l_u));
    }

    int update(char key, @NotNull IntUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(char, IntUnaryOperator)
     */
    @Deprecated
    default Integer update(Character key, @NotNull Function<? super Integer, ? extends Integer> updateFunction) {
        return this.update(key.charValue(), (int l_t) -> updateFunction.apply(l_t).intValue());
    }

    int remapping(char key, @NotNull CharIntBiFunction<? extends Character> remappingFunction, IntIntBiFunction<? extends Integer> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(char, CharIntBiFunction, IntIntBiFunction)
     */
    @Deprecated
    default Integer remapping(Character key, @NotNull BiFunction<? super Character, ? super Integer, ? extends Character> remappingFunction, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.charValue(), (char l_t, int l_u) -> remappingFunction.apply(l_t, l_u), (int l_t, int l_u) -> mergeFunction.apply(l_t, l_u));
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

    boolean containsValue(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(int)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Integer)) return false;
        return this.containsValue(((Integer) value).intValue());
    }

    void forEach(@NotNull CharIntBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(CharIntBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Character, ? super Integer> action) {
        this.forEach((char l_t, int l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull CharIntBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(CharIntBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Character, ? super Integer, ? extends Integer> function) {
        this.replaceAll((char l_t, int l_u) -> function.apply(l_t, l_u).intValue());
    }

    boolean removeIf(@NotNull CharIntBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(CharIntBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Character, ? super Integer> filter) {
        return this.removeIf((char l_t, int l_u) -> filter.test(l_t, l_u));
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
    default Integer setDefaultReturnValue(Integer newDefault) {
        return this.setDefaultReturnValue(newDefault.intValue());
    }

    @NotNull
    CharSet keySet();

    @NotNull
    IntCollection values();

    @NotNull
    EntrySetExt<CharIntMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Character, Integer>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Character, Integer> {
        char getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Character getKey() {
            return this.getKeyRaw();
        }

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
        default Integer setValue(Integer value) {
            return this.setValue(value.intValue());
        }
    }

}
