package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortCharBidiMap;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortSet;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Type specialization interface.
 *
 * @see BidiMap
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface CharShortBidiMap extends BidiMap<Character, Short>, CharShortMap {
    char getKey(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(short)
     */
    @Deprecated
    default Character getKey(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.getKey(((Short) value).shortValue());
    }

    char getKeyOrDefault(short value, char defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(short, char)
     */
    @Deprecated
    default Character getKeyOrDefault(Object value, Character defaultKey) {
        if (value == null || !(value instanceof Short)) return defaultKey;
        return this.getKeyOrDefault(((Short) value).shortValue(), defaultKey.charValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(char, short)
     */
    @Deprecated
    default Short put(Character key, Short value) {
        return CharShortMap.super.put(key, value);
    }

    short putUnique(char key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(char, short)
     */
    @Deprecated
    default Short putUnique(Character key, Short value) {
        return this.putUnique(key.charValue(), value.shortValue());
    }

    char removeValue(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short)
     */
    @Deprecated
    default Character removeValue(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.removeValue(((Short) value).shortValue());
    }

    boolean removeValue(short value, char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short, char)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Character)) return false;
        if (value == null || !(value instanceof Short)) return false;
        return this.removeValue(((Short) value).shortValue(), ((Character) key).charValue());
    }

    char getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Character getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    char setDefaultReturnKey(char newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(char)
     */
    @Deprecated
    default Character setDefaultReturnKey(@Nullable Character newDefault) {
        return this.setDefaultReturnKey(newDefault.charValue());
    }

    @NotNull ShortSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Character, Short>> entrySet() {
        return CharShortMap.super.entrySet();
    }

    @NotNull ShortCharBidiMap inverse();
}
