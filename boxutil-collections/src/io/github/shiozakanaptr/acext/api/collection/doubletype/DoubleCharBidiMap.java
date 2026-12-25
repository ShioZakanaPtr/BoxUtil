package io.github.shiozakanaptr.acext.api.collection.doubletype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharDoubleBidiMap;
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
public interface DoubleCharBidiMap extends BidiMap<Double, Character>, DoubleCharMap {
    double getKey(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(char)
     */
    @Deprecated
    default Double getKey(Object value) {
        if (value == null || !(value instanceof Character)) return null;
        return this.getKey(((Character) value).charValue());
    }

    double getKeyOrDefault(char value, double defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(char, double)
     */
    @Deprecated
    default Double getKeyOrDefault(Object value, Double defaultKey) {
        if (value == null || !(value instanceof Character)) return defaultKey;
        return this.getKeyOrDefault(((Character) value).charValue(), defaultKey.doubleValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(double, char)
     */
    @Deprecated
    default Character put(Double key, Character value) {
        return DoubleCharMap.super.put(key, value);
    }

    char putUnique(double key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(double, char)
     */
    @Deprecated
    default Character putUnique(Double key, Character value) {
        return this.putUnique(key.doubleValue(), value.charValue());
    }

    double removeValue(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(char)
     */
    @Deprecated
    default Double removeValue(Object value) {
        if (value == null || !(value instanceof Character)) return null;
        return this.removeValue(((Character) value).charValue());
    }

    boolean removeValue(char value, double key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(char, double)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Double)) return false;
        if (value == null || !(value instanceof Character)) return false;
        return this.removeValue(((Character) value).charValue(), ((Double) key).doubleValue());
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

    @NotNull CharSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Double, Character>> entrySet() {
        return DoubleCharMap.super.entrySet();
    }

    @NotNull CharDoubleBidiMap inverse();
}
