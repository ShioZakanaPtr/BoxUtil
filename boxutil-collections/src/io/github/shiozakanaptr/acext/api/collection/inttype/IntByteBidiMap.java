package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteIntBidiMap;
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
public interface IntByteBidiMap extends BidiMap<Integer, Byte>, IntByteMap {
    int getKey(byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(byte)
     */
    @Deprecated
    default Integer getKey(Object value) {
        if (value == null || !(value instanceof Byte)) return null;
        return this.getKey(((Byte) value).byteValue());
    }

    int getKeyOrDefault(byte value, int defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(byte, int)
     */
    @Deprecated
    default Integer getKeyOrDefault(Object value, Integer defaultKey) {
        if (value == null || !(value instanceof Byte)) return defaultKey;
        return this.getKeyOrDefault(((Byte) value).byteValue(), defaultKey.intValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, byte)
     */
    @Deprecated
    default Byte put(Integer key, Byte value) {
        return IntByteMap.super.put(key, value);
    }

    byte putUnique(int key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(int, byte)
     */
    @Deprecated
    default Byte putUnique(Integer key, Byte value) {
        return this.putUnique(key.intValue(), value.byteValue());
    }

    int removeValue(byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(byte)
     */
    @Deprecated
    default Integer removeValue(Object value) {
        if (value == null || !(value instanceof Byte)) return null;
        return this.removeValue(((Byte) value).byteValue());
    }

    boolean removeValue(byte value, int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(byte, int)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Integer)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.removeValue(((Byte) value).byteValue(), ((Integer) key).intValue());
    }

    int getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Integer getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    int setDefaultReturnKey(int newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(int)
     */
    @Deprecated
    default Integer setDefaultReturnKey(@Nullable Integer newDefault) {
        return this.setDefaultReturnKey(newDefault.intValue());
    }

    @NotNull ByteSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Integer, Byte>> entrySet() {
        return IntByteMap.super.entrySet();
    }

    @NotNull ByteIntBidiMap inverse();
}
