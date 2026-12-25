package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleIntBidiMap;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleSet;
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
public interface IntDoubleBidiMap extends BidiMap<Integer, Double>, IntDoubleMap {
    int getKey(double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(double)
     */
    @Deprecated
    default Integer getKey(Object value) {
        if (value == null || !(value instanceof Double)) return null;
        return this.getKey(((Double) value).doubleValue());
    }

    int getKeyOrDefault(double value, int defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(double, int)
     */
    @Deprecated
    default Integer getKeyOrDefault(Object value, Integer defaultKey) {
        if (value == null || !(value instanceof Double)) return defaultKey;
        return this.getKeyOrDefault(((Double) value).doubleValue(), defaultKey.intValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, double)
     */
    @Deprecated
    default Double put(Integer key, Double value) {
        return IntDoubleMap.super.put(key, value);
    }

    double putUnique(int key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(int, double)
     */
    @Deprecated
    default Double putUnique(Integer key, Double value) {
        return this.putUnique(key.intValue(), value.doubleValue());
    }

    int removeValue(double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(double)
     */
    @Deprecated
    default Integer removeValue(Object value) {
        if (value == null || !(value instanceof Double)) return null;
        return this.removeValue(((Double) value).doubleValue());
    }

    boolean removeValue(double value, int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(double, int)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Integer)) return false;
        if (value == null || !(value instanceof Double)) return false;
        return this.removeValue(((Double) value).doubleValue(), ((Integer) key).intValue());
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

    @NotNull DoubleSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Integer, Double>> entrySet() {
        return IntDoubleMap.super.entrySet();
    }

    @NotNull DoubleIntBidiMap inverse();
}
