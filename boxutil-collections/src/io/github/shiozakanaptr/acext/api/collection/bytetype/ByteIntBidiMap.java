package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntByteBidiMap;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntSet;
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
public interface ByteIntBidiMap extends BidiMap<Byte, Integer>, ByteIntMap {
    byte getKey(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(int)
     */
    @Deprecated
    default Byte getKey(Object value) {
        if (value == null || !(value instanceof Integer)) return null;
        return this.getKey(((Integer) value).intValue());
    }

    byte getKeyOrDefault(int value, byte defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(int, byte)
     */
    @Deprecated
    default Byte getKeyOrDefault(Object value, Byte defaultKey) {
        if (value == null || !(value instanceof Integer)) return defaultKey;
        return this.getKeyOrDefault(((Integer) value).intValue(), defaultKey.byteValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(byte, int)
     */
    @Deprecated
    default Integer put(Byte key, Integer value) {
        return ByteIntMap.super.put(key, value);
    }

    int putUnique(byte key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(byte, int)
     */
    @Deprecated
    default Integer putUnique(Byte key, Integer value) {
        return this.putUnique(key.byteValue(), value.intValue());
    }

    byte removeValue(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(int)
     */
    @Deprecated
    default Byte removeValue(Object value) {
        if (value == null || !(value instanceof Integer)) return null;
        return this.removeValue(((Integer) value).intValue());
    }

    boolean removeValue(int value, byte key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(int, byte)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Byte)) return false;
        if (value == null || !(value instanceof Integer)) return false;
        return this.removeValue(((Integer) value).intValue(), ((Byte) key).byteValue());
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

    @NotNull IntSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Byte, Integer>> entrySet() {
        return ByteIntMap.super.entrySet();
    }

    @NotNull IntByteBidiMap inverse();
}
