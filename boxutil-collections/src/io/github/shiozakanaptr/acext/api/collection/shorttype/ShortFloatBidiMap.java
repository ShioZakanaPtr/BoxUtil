package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.floattype.FloatShortBidiMap;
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
public interface ShortFloatBidiMap extends BidiMap<Short, Float>, ShortFloatMap {
    short getKey(float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(float)
     */
    @Deprecated
    default Short getKey(Object value) {
        if (value == null || !(value instanceof Float)) return null;
        return this.getKey(((Float) value).floatValue());
    }

    short getKeyOrDefault(float value, short defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(float, short)
     */
    @Deprecated
    default Short getKeyOrDefault(Object value, Short defaultKey) {
        if (value == null || !(value instanceof Float)) return defaultKey;
        return this.getKeyOrDefault(((Float) value).floatValue(), defaultKey.shortValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(short, float)
     */
    @Deprecated
    default Float put(Short key, Float value) {
        return ShortFloatMap.super.put(key, value);
    }

    float putUnique(short key, float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(short, float)
     */
    @Deprecated
    default Float putUnique(Short key, Float value) {
        return this.putUnique(key.shortValue(), value.floatValue());
    }

    short removeValue(float value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(float)
     */
    @Deprecated
    default Short removeValue(Object value) {
        if (value == null || !(value instanceof Float)) return null;
        return this.removeValue(((Float) value).floatValue());
    }

    boolean removeValue(float value, short key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(float, short)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Short)) return false;
        if (value == null || !(value instanceof Float)) return false;
        return this.removeValue(((Float) value).floatValue(), ((Short) key).shortValue());
    }

    short getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Short getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    short setDefaultReturnKey(short newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(short)
     */
    @Deprecated
    default Short setDefaultReturnKey(@Nullable Short newDefault) {
        return this.setDefaultReturnKey(newDefault.shortValue());
    }

    @NotNull FloatSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Short, Float>> entrySet() {
        return ShortFloatMap.super.entrySet();
    }

    @NotNull FloatShortBidiMap inverse();
}
