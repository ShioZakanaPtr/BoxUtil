package io.github.shiozakanaptr.acext.api.collection.doubletype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntDoubleBidiMap;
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
public interface DoubleIntBidiMap extends BidiMap<Double, Integer>, DoubleIntMap {
    double getKey(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(int)
     */
    @Deprecated
    default Double getKey(Object value) {
        if (value == null || !(value instanceof Integer)) return null;
        return this.getKey(((Integer) value).intValue());
    }

    double getKeyOrDefault(int value, double defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(int, double)
     */
    @Deprecated
    default Double getKeyOrDefault(Object value, Double defaultKey) {
        if (value == null || !(value instanceof Integer)) return defaultKey;
        return this.getKeyOrDefault(((Integer) value).intValue(), defaultKey.doubleValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(double, int)
     */
    @Deprecated
    default Integer put(Double key, Integer value) {
        return DoubleIntMap.super.put(key, value);
    }

    int putUnique(double key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(double, int)
     */
    @Deprecated
    default Integer putUnique(Double key, Integer value) {
        return this.putUnique(key.doubleValue(), value.intValue());
    }

    double removeValue(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(int)
     */
    @Deprecated
    default Double removeValue(Object value) {
        if (value == null || !(value instanceof Integer)) return null;
        return this.removeValue(((Integer) value).intValue());
    }

    boolean removeValue(int value, double key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(int, double)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Double)) return false;
        if (value == null || !(value instanceof Integer)) return false;
        return this.removeValue(((Integer) value).intValue(), ((Double) key).doubleValue());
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

    @NotNull IntSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Double, Integer>> entrySet() {
        return DoubleIntMap.super.entrySet();
    }

    @NotNull IntDoubleBidiMap inverse();
}
