package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortIntBidiMap;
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
public interface IntShortBidiMap extends BidiMap<Integer, Short>, IntShortMap {
    int getKey(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(short)
     */
    @Deprecated
    default Integer getKey(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.getKey(((Short) value).shortValue());
    }

    int getKeyOrDefault(short value, int defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(short, int)
     */
    @Deprecated
    default Integer getKeyOrDefault(Object value, Integer defaultKey) {
        if (value == null || !(value instanceof Short)) return defaultKey;
        return this.getKeyOrDefault(((Short) value).shortValue(), defaultKey.intValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(int, short)
     */
    @Deprecated
    default Short put(Integer key, Short value) {
        return IntShortMap.super.put(key, value);
    }

    short putUnique(int key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(int, short)
     */
    @Deprecated
    default Short putUnique(Integer key, Short value) {
        return this.putUnique(key.intValue(), value.shortValue());
    }

    int removeValue(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short)
     */
    @Deprecated
    default Integer removeValue(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.removeValue(((Short) value).shortValue());
    }

    boolean removeValue(short value, int key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short, int)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Integer)) return false;
        if (value == null || !(value instanceof Short)) return false;
        return this.removeValue(((Short) value).shortValue(), ((Integer) key).intValue());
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

    @NotNull ShortSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Integer, Short>> entrySet() {
        return IntShortMap.super.entrySet();
    }

    @NotNull ShortIntBidiMap inverse();
}
