package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortByteBidiMap;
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
public interface ByteShortBidiMap extends BidiMap<Byte, Short>, ByteShortMap {
    byte getKey(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(short)
     */
    @Deprecated
    default Byte getKey(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.getKey(((Short) value).shortValue());
    }

    byte getKeyOrDefault(short value, byte defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(short, byte)
     */
    @Deprecated
    default Byte getKeyOrDefault(Object value, Byte defaultKey) {
        if (value == null || !(value instanceof Short)) return defaultKey;
        return this.getKeyOrDefault(((Short) value).shortValue(), defaultKey.byteValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(byte, short)
     */
    @Deprecated
    default Short put(Byte key, Short value) {
        return ByteShortMap.super.put(key, value);
    }

    short putUnique(byte key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(byte, short)
     */
    @Deprecated
    default Short putUnique(Byte key, Short value) {
        return this.putUnique(key.byteValue(), value.shortValue());
    }

    byte removeValue(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short)
     */
    @Deprecated
    default Byte removeValue(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.removeValue(((Short) value).shortValue());
    }

    boolean removeValue(short value, byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short, byte)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Byte)) return false;
        if (value == null || !(value instanceof Short)) return false;
        return this.removeValue(((Short) value).shortValue(), ((Byte) key).byteValue());
    }

    byte getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Byte getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    byte setDefaultReturnKey(byte newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(byte)
     */
    @Deprecated
    default Byte setDefaultReturnKey(@Nullable Byte newDefault) {
        return this.setDefaultReturnKey(newDefault.byteValue());
    }

    @NotNull ShortSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Byte, Short>> entrySet() {
        return ByteShortMap.super.entrySet();
    }

    @NotNull ShortByteBidiMap inverse();
}
