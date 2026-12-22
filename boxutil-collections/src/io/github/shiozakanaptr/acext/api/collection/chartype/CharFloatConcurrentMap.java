package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.ConcurrentMapExt;
import io.github.shiozakanaptr.acext.util.function.chartype.*;
import io.github.shiozakanaptr.acext.util.function.floattype.*;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.BiFunction;

/**
 * Type specialization interface.
 *
 * @see ConcurrentMapExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface CharFloatConcurrentMap extends CharFloatMap, ConcurrentMapExt<Character, Float> {
    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(char, float)
     */
    @Deprecated
    default Float getOrDefault(Object key, Float defaultValue) {
        return CharFloatMap.super.getOrDefault(key, defaultValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(char, float)
     */
    @Deprecated
    default Float putIfAbsent(Character key, Float value) {
        return CharFloatMap.super.putIfAbsent(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(char, float)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        return CharFloatMap.super.remove(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, float)
     */
    @Deprecated
    default Float replace(Character key, Float value) {
        return CharFloatMap.super.replace(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, float, float)
     */
    @Deprecated
    default boolean replace(Character key, Float oldValue, Float newValue) {
        return CharFloatMap.super.replace(key, oldValue, newValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(char, CharFunction)
     */
    @Deprecated
    default Float computeIfAbsent(Character key, @NotNull Function<? super Character, ? extends Float> mappingFunction) {
        return CharFloatMap.super.computeIfAbsent(key, mappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(char, CharFloatBiFunction)
     */
    @Deprecated
    default Float computeIfPresent(Character key, @NotNull BiFunction<? super Character, ? super Float, ? extends Float> remappingFunction) {
        return CharFloatMap.super.computeIfPresent(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(char, CharFloatBiFunction)
     */
    @Deprecated
    default Float compute(Character key, @NotNull BiFunction<? super Character, ? super Float, ? extends Float> remappingFunction) {
        return CharFloatMap.super.compute(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(char, float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float merge(Character key, @NotNull Float value, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return CharFloatMap.super.merge(key, value, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(char, FloatUnaryOperator)
     */
    @Deprecated
    default Float update(Character key, @NotNull Function<? super Float, ? extends Float> updateFunction) {
        return CharFloatMap.super.update(key, updateFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(char, CharFloatBiFunction, FloatFloatBiFunction)
     */
    @Deprecated
    default Float remapping(Character key, @NotNull BiFunction<? super Character, ? super Float, ? extends Character> remappingFunction, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> mergeFunction) {
        return CharFloatMap.super.remapping(key, remappingFunction, mergeFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(char, char)
     */
    @Deprecated
    default boolean swapAt(Character from, Character to) {
        return CharFloatMap.super.swapAt(from, to);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(CharFloatBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Character, ? super Float> action) {
        CharFloatMap.super.forEach(action);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(CharFloatBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Character, ? super Float, ? extends Float> function) {
        CharFloatMap.super.replaceAll(function);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(CharFloatBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Character, ? super Float> filter) {
        return CharFloatMap.super.removeIf(filter);
    }
}
