package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatCharBidiMap;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatSet;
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
public interface CharFloatBidiMap extends BidiMap<Character, Float>, CharFloatMap {
    char getKey(float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(float)
     */
    @Deprecated
    default Character getKey(Object value) {
        if (value == null || !(value instanceof Float)) return null;
        return this.getKey(((Float) value).floatValue());
    }

    char getKeyOrDefault(float value, char defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(float, char)
     */
    @Deprecated
    default Character getKeyOrDefault(Object value, Character defaultKey) {
        if (value == null || !(value instanceof Float)) return defaultKey;
        return this.getKeyOrDefault(((Float) value).floatValue(), defaultKey.charValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(char, float)
     */
    @Deprecated
    default Float put(Character key, Float value) {
        return CharFloatMap.super.put(key, value);
    }

    float putUnique(char key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(char, float)
     */
    @Deprecated
    default Float putUnique(Character key, Float value) {
        return this.putUnique(key.charValue(), value.floatValue());
    }

    char removeValue(float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(float)
     */
    @Deprecated
    default Character removeValue(Object value) {
        if (value == null || !(value instanceof Float)) return null;
        return this.removeValue(((Float) value).floatValue());
    }

    boolean removeValue(float value, char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(float, char)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Character)) return false;
        if (value == null || !(value instanceof Float)) return false;
        return this.removeValue(((Float) value).floatValue(), ((Character) key).charValue());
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

    @NotNull FloatSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Character, Float>> entrySet() {
        return CharFloatMap.super.entrySet();
    }

    @NotNull FloatCharBidiMap inverse();
}
