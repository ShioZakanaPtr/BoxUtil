package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.shorttype.ShortLongBidiMap;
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
public interface LongShortBidiMap extends BidiMap<Long, Short>, LongShortMap {
    long getKey(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(short)
     */
    @Deprecated
    default Long getKey(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.getKey(((Short) value).shortValue());
    }

    long getKeyOrDefault(short value, long defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(short, long)
     */
    @Deprecated
    default Long getKeyOrDefault(Object value, Long defaultKey) {
        if (value == null || !(value instanceof Short)) return defaultKey;
        return this.getKeyOrDefault(((Short) value).shortValue(), defaultKey.longValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, short)
     */
    @Deprecated
    default Short put(Long key, Short value) {
        return LongShortMap.super.put(key, value);
    }

    short putUnique(long key, short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(long, short)
     */
    @Deprecated
    default Short putUnique(Long key, Short value) {
        return this.putUnique(key.longValue(), value.shortValue());
    }

    long removeValue(short value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short)
     */
    @Deprecated
    default Long removeValue(Object value) {
        if (value == null || !(value instanceof Short)) return null;
        return this.removeValue(((Short) value).shortValue());
    }

    boolean removeValue(short value, long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(short, long)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Long)) return false;
        if (value == null || !(value instanceof Short)) return false;
        return this.removeValue(((Short) value).shortValue(), ((Long) key).longValue());
    }

    long getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Long getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    long setDefaultReturnKey(long newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(long)
     */
    @Deprecated
    default Long setDefaultReturnKey(@Nullable Long newDefault) {
        return this.setDefaultReturnKey(newDefault.longValue());
    }

    @NotNull ShortSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Long, Short>> entrySet() {
        return LongShortMap.super.entrySet();
    }

    @NotNull ShortLongBidiMap inverse();
}
