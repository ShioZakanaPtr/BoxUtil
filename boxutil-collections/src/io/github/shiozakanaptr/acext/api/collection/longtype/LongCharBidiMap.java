package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharLongBidiMap;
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
public interface LongCharBidiMap extends BidiMap<Long, Character>, LongCharMap {
    long getKey(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(char)
     */
    @Deprecated
    default Long getKey(Object value) {
        if (value == null || !(value instanceof Character)) return null;
        return this.getKey(((Character) value).charValue());
    }

    long getKeyOrDefault(char value, long defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(char, long)
     */
    @Deprecated
    default Long getKeyOrDefault(Object value, Long defaultKey) {
        if (value == null || !(value instanceof Character)) return defaultKey;
        return this.getKeyOrDefault(((Character) value).charValue(), defaultKey.longValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(long, char)
     */
    @Deprecated
    default Character put(Long key, Character value) {
        return LongCharMap.super.put(key, value);
    }

    char putUnique(long key, char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(long, char)
     */
    @Deprecated
    default Character putUnique(Long key, Character value) {
        return this.putUnique(key.longValue(), value.charValue());
    }

    long removeValue(char value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(char)
     */
    @Deprecated
    default Long removeValue(Object value) {
        if (value == null || !(value instanceof Character)) return null;
        return this.removeValue(((Character) value).charValue());
    }

    boolean removeValue(char value, long key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(char, long)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Long)) return false;
        if (value == null || !(value instanceof Character)) return false;
        return this.removeValue(((Character) value).charValue(), ((Long) key).longValue());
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

    @NotNull CharSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Long, Character>> entrySet() {
        return LongCharMap.super.entrySet();
    }

    @NotNull CharLongBidiMap inverse();
}
