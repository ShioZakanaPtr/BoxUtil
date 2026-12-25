package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharCollection;
import io.github.shiozakanaptr.acext.util.function.bytetype.*;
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
public interface ByteCharMap extends MapExt<Byte, Character>, ByteToCharFunction {
    default char applyAs(byte key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(byte)
     */
    @Deprecated
    default Character apply(Byte key) {
        return this.get(key);
    }

    char get(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(byte)
     */
    @Deprecated
    default Character get(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.get(((Byte) key).byteValue());
    }

    char getOrDefault(byte key, char defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(byte, char)
     */
    @Deprecated
    default Character getOrDefault(Object key, Character defaultValue) {
        if (key == null || !(key instanceof Byte)) return defaultValue;
        return this.getOrDefault(((Byte) key).byteValue(), defaultValue.charValue());
    }

    char put(byte key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(byte, char)
     */
    @Deprecated
    default Character put(Byte key, Character value) {
        return this.put(key.byteValue(), value.charValue());
    }

    char putIfAbsent(byte key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(byte, char)
     */
    @Deprecated
    default Character putIfAbsent(Byte key, Character value) {
        return this.putIfAbsent(key.byteValue(), value.charValue());
    }

    char getAndAdd(byte key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(byte, char)
     */
    @Deprecated
    default Character getAndAdd(Byte key, Character value) {
        return this.getAndAdd(key.byteValue(), value.charValue());
    }

    char remove(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte)
     */
    @Deprecated
    default Character remove(Object key) {
        if (key == null || !(key instanceof Byte)) return null;
        return this.remove(((Byte) key).byteValue());
    }

    boolean remove(byte key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte, char)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Byte)) return false;
        if (value == null || !(value instanceof Character)) return false;
        return this.remove(((Byte) key).byteValue(), ((Character) value).charValue());
    }

    char replace(byte key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, char)
     */
    @Deprecated
    default Character replace(Byte key, Character value) {
        if (key == null) return null;
        return this.replace(key.byteValue(), value.charValue());
    }

    boolean replace(byte key, char oldValue, char newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, char, char)
     */
    @Deprecated
    default boolean replace(Byte key, Character oldValue, Character newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.byteValue(), oldValue.charValue(), newValue.charValue());
    }

    char computeIfAbsent(byte key, @NotNull ByteFunction<? extends Character> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(byte, ByteFunction)
     */
    @Deprecated
    default Character computeIfAbsent(Byte key, @NotNull Function<? super Byte, ? extends Character> mappingFunction) {
        return this.computeIfAbsent(key.byteValue(), (Byte l_t) -> mappingFunction.apply(l_t));
    }

    char computeIfPresent(byte key, @NotNull ByteCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(byte, ByteCharBiFunction)
     */
    @Deprecated
    default Character computeIfPresent(Byte key, @NotNull BiFunction<? super Byte, ? super Character, ? extends Character> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.byteValue(), (byte l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char compute(byte key, @NotNull ByteCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(byte, ByteCharBiFunction)
     */
    @Deprecated
    default Character compute(Byte key, @NotNull BiFunction<? super Byte, ? super Character, ? extends Character> remappingFunction) {
        return this.compute(key.byteValue(), (byte l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char merge(byte key, char value, @NotNull CharCharBiFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(byte, char, CharCharBiFunction)
     */
    @Deprecated
    default Character merge(Byte key, @NotNull Character value, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return this.merge(key.byteValue(), value.charValue(), (char l_t, char l_u) -> remappingFunction.apply(l_t, l_u));
    }

    char update(byte key, @NotNull CharUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(byte, CharUnaryOperator)
     */
    @Deprecated
    default Character update(Byte key, @NotNull Function<? super Character, ? extends Character> updateFunction) {
        return this.update(key.byteValue(), (char l_t) -> updateFunction.apply(l_t).charValue());
    }

    char remapping(byte key, @NotNull ByteCharBiFunction<? extends Byte> remappingFunction, CharCharBiFunction<? extends Character> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(byte, ByteCharBiFunction, CharCharBiFunction)
     */
    @Deprecated
    default Character remapping(Byte key, @NotNull BiFunction<? super Byte, ? super Character, ? extends Byte> remappingFunction, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.byteValue(), (byte l_t, char l_u) -> remappingFunction.apply(l_t, l_u), (char l_t, char l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(byte from, byte to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(byte, byte)
     */
    @Deprecated
    default boolean swapAt(Byte from, Byte to) {
        return this.swapAt(from.byteValue(), to.byteValue());
    }

    boolean containsKey(byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(byte)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Byte)) return false;
        return this.containsKey(((Byte) key).byteValue());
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

    void forEach(@NotNull ByteCharBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ByteCharBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Byte, ? super Character> action) {
        this.forEach((byte l_t, char l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull ByteCharBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ByteCharBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Byte, ? super Character, ? extends Character> function) {
        this.replaceAll((byte l_t, char l_u) -> function.apply(l_t, l_u).charValue());
    }

    boolean removeIf(@NotNull ByteCharBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ByteCharBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Byte, ? super Character> filter) {
        return this.removeIf((byte l_t, char l_u) -> filter.test(l_t, l_u));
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
    ByteSet keySet();

    @NotNull
    CharCollection values();

    @NotNull
    EntrySetExt<ByteCharMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Byte, Character>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Byte, Character> {
        byte getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Byte getKey() {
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
