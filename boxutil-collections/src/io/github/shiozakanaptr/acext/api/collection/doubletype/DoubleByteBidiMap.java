package io.github.shiozakanaptr.acext.api.collection.doubletype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteDoubleBidiMap;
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
public interface DoubleByteBidiMap extends BidiMap<Double, Byte>, DoubleByteMap {
    double getKey(byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(byte)
     */
    @Deprecated
    default Double getKey(Object value) {
        if (value == null || !(value instanceof Byte)) return null;
        return this.getKey(((Byte) value).byteValue());
    }

    double getKeyOrDefault(byte value, double defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(byte, double)
     */
    @Deprecated
    default Double getKeyOrDefault(Object value, Double defaultKey) {
        if (value == null || !(value instanceof Byte)) return defaultKey;
        return this.getKeyOrDefault(((Byte) value).byteValue(), defaultKey.doubleValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(double, byte)
     */
    @Deprecated
    default Byte put(Double key, Byte value) {
        return DoubleByteMap.super.put(key, value);
    }

    byte putUnique(double key, byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(double, byte)
     */
    @Deprecated
    default Byte putUnique(Double key, Byte value) {
        return this.putUnique(key.doubleValue(), value.byteValue());
    }

    double removeValue(byte value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(byte)
     */
    @Deprecated
    default Double removeValue(Object value) {
        if (value == null || !(value instanceof Byte)) return null;
        return this.removeValue(((Byte) value).byteValue());
    }

    boolean removeValue(byte value, double key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(byte, double)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Double)) return false;
        if (value == null || !(value instanceof Byte)) return false;
        return this.removeValue(((Byte) value).byteValue(), ((Double) key).doubleValue());
    }

    double getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Double getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    double setDefaultReturnKey(double newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(double)
     */
    @Deprecated
    default Double setDefaultReturnKey(@Nullable Double newDefault) {
        return this.setDefaultReturnKey(newDefault.doubleValue());
    }

    @NotNull ByteSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Double, Byte>> entrySet() {
        return DoubleByteMap.super.entrySet();
    }

    @NotNull ByteDoubleBidiMap inverse();
}
