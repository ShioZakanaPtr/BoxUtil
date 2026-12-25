package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteFloatBidiMap;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteSet;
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
public interface FloatByteBidiMap extends BidiMap<Float, Byte>, FloatByteMap {
    float getKey(byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(byte)
     */
    @Deprecated
    default Float getKey(Object value) {
        if (value == null || !(value instanceof Byte)) return null;
        return this.getKey(((Byte) value).byteValue());
    }

    float getKeyOrDefault(byte value, float defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(byte, float)
     */
    @Deprecated
    default Float getKeyOrDefault(Object value, Float defaultKey) {
        if (value == null || !(value instanceof Byte)) return defaultKey;
        return this.getKeyOrDefault(((Byte) value).byteValue(), defaultKey.floatValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(float, byte)
     */
    @Deprecated
    default Byte put(Float key, Byte value) {
        return FloatByteMap.super.put(key, value);
    }

    byte putUnique(float key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(float, byte)
     */
    @Deprecated
    default Byte putUnique(Float key, Byte value) {
        return this.putUnique(key.floatValue(), value.byteValue());
    }

    float removeValue(byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(byte)
     */
    @Deprecated
    default Float removeValue(Object value) {
        if (value == null || !(value instanceof Byte)) return null;
        return this.removeValue(((Byte) value).byteValue());
    }

    boolean removeValue(byte value, float key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(byte, float)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Float)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.removeValue(((Byte) value).byteValue(), ((Float) key).floatValue());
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

    @NotNull ByteSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Float, Byte>> entrySet() {
        return FloatByteMap.super.entrySet();
    }

    @NotNull ByteFloatBidiMap inverse();
}
