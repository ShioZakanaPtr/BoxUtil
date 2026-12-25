package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.inttype.IntLongBidiMap;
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
public interface LongIntBidiMap extends BidiMap<Long, Integer>, LongIntMap {
    long getKey(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(int)
     */
    @Deprecated
    default Long getKey(Object value) {
        if (value == null || !(value instanceof Integer)) return null;
        return this.getKey(((Integer) value).intValue());
    }

    long getKeyOrDefault(int value, long defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(int, long)
     */
    @Deprecated
    default Long getKeyOrDefault(Object value, Long defaultKey) {
        if (value == null || !(value instanceof Integer)) return defaultKey;
        return this.getKeyOrDefault(((Integer) value).intValue(), defaultKey.longValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, int)
     */
    @Deprecated
    default Integer put(Long key, Integer value) {
        return LongIntMap.super.put(key, value);
    }

    int putUnique(long key, int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(long, int)
     */
    @Deprecated
    default Integer putUnique(Long key, Integer value) {
        return this.putUnique(key.longValue(), value.intValue());
    }

    long removeValue(int value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(int)
     */
    @Deprecated
    default Long removeValue(Object value) {
        if (value == null || !(value instanceof Integer)) return null;
        return this.removeValue(((Integer) value).intValue());
    }

    boolean removeValue(int value, long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(int, long)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Long)) return false;
        if (value == null || !(value instanceof Integer)) return false;
        return this.removeValue(((Integer) value).intValue(), ((Long) key).longValue());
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

    @NotNull IntSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Long, Integer>> entrySet() {
        return LongIntMap.super.entrySet();
    }

    @NotNull IntLongBidiMap inverse();
}
