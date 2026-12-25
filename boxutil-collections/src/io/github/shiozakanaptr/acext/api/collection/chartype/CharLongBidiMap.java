package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.BidiMap;
import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongCharBidiMap;
import io.github.shiozakanaptr.acext.api.collection.longtype.LongSet;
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
public interface CharLongBidiMap extends BidiMap<Character, Long>, CharLongMap {
    char getKey(long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKey(long)
     */
    @Deprecated
    default Character getKey(Object value) {
        if (value == null || !(value instanceof Long)) return null;
        return this.getKey(((Long) value).longValue());
    }

    char getKeyOrDefault(long value, char defaultKey);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getKeyOrDefault(long, char)
     */
    @Deprecated
    default Character getKeyOrDefault(Object value, Character defaultKey) {
        if (value == null || !(value instanceof Long)) return defaultKey;
        return this.getKeyOrDefault(((Long) value).longValue(), defaultKey.charValue());
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(char, long)
     */
    @Deprecated
    default Long put(Character key, Long value) {
        return CharLongMap.super.put(key, value);
    }

    long putUnique(char key, long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putUnique(char, long)
     */
    @Deprecated
    default Long putUnique(Character key, Long value) {
        return this.putUnique(key.charValue(), value.longValue());
    }

    char removeValue(long value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(long)
     */
    @Deprecated
    default Character removeValue(Object value) {
        if (value == null || !(value instanceof Long)) return null;
        return this.removeValue(((Long) value).longValue());
    }

    boolean removeValue(long value, char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeValue(long, char)
     */
    @Deprecated
    default boolean removeValue(Object value, Object key) {
        if (key == null || !(key instanceof Character)) return false;
        if (value == null || !(value instanceof Long)) return false;
        return this.removeValue(((Long) value).longValue(), ((Character) key).charValue());
    }

    char getDefaultReturnKeyRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnKeyRaw()
     */
    @Deprecated
    default Character getDefaultReturnKey() {
        return this.getDefaultReturnKeyRaw();
    }

    char setDefaultReturnKey(char newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnKey(char)
     */
    @Deprecated
    default Character setDefaultReturnKey(@Nullable Character newDefault) {
        return this.setDefaultReturnKey(newDefault.charValue());
    }

    @NotNull LongSet values();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    default @NotNull EntrySetExt<MapExt.Entry<Character, Long>> entrySet() {
        return CharLongMap.super.entrySet();
    }

    @NotNull LongCharBidiMap inverse();
}
