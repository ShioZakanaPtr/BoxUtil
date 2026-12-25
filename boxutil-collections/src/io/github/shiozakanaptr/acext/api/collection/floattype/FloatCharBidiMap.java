package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharFloatBidiMap;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharSet;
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
public interface FloatCharBidiMap extends BidiMap<Float, Character>, FloatCharMap {
    float getKey(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(char)
     */
    @Deprecated
    default Float getKey(Object value) {
        if (value == null || !(value instanceof Character)) return null;
        return this.getKey(((Character) value).charValue());
    }

    float getKeyOrDefault(char value, float defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(char, float)
     */
    @Deprecated
    default Float getKeyOrDefault(Object value, Float defaultKey) {
        if (value == null || !(value instanceof Character)) return defaultKey;
        return this.getKeyOrDefault(((Character) value).charValue(), defaultKey.floatValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(float, char)
     */
    @Deprecated
    default Character put(Float key, Character value) {
        return FloatCharMap.super.put(key, value);
    }

    char putUnique(float key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(float, char)
     */
    @Deprecated
    default Character putUnique(Float key, Character value) {
        return this.putUnique(key.floatValue(), value.charValue());
    }

    float removeValue(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(char)
     */
    @Deprecated
    default Float removeValue(Object value) {
        if (value == null || !(value instanceof Character)) return null;
        return this.removeValue(((Character) value).charValue());
    }

    boolean removeValue(char value, float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(char, float)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Float)) return false;
        if (value == null || !(value instanceof Character)) return false;
        return this.removeValue(((Character) value).charValue(), ((Float) key).floatValue());
    }

    float getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Float getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    float setDefaultReturnKey(float newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(float)
     */
    @Deprecated
    default Float setDefaultReturnKey(@Nullable Float newDefault) {
        return this.setDefaultReturnKey(newDefault.floatValue());
    }

    @NotNull CharSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Float, Character>> entrySet() {
        return FloatCharMap.super.entrySet();
    }

    @NotNull CharFloatBidiMap inverse();
}
