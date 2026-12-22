package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.ConcurrentMapExt;
import io.github.shiozakanaptr.acext.util.function.floattype.*;
import io.github.shiozakanaptr.acext.util.function.chartype.*;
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
public interface FloatCharConcurrentMap extends FloatCharMap, ConcurrentMapExt<Float, Character> {
    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(float, char)
     */
    @Deprecated
    default Character getOrDefault(Object key, Character defaultValue) {
        return FloatCharMap.super.getOrDefault(key, defaultValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(float, char)
     */
    @Deprecated
    default Character putIfAbsent(Float key, Character value) {
        return FloatCharMap.super.putIfAbsent(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float, char)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        return FloatCharMap.super.remove(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, char)
     */
    @Deprecated
    default Character replace(Float key, Character value) {
        return FloatCharMap.super.replace(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, char, char)
     */
    @Deprecated
    default boolean replace(Float key, Character oldValue, Character newValue) {
        return FloatCharMap.super.replace(key, oldValue, newValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(float, FloatFunction)
     */
    @Deprecated
    default Character computeIfAbsent(Float key, @NotNull Function<? super Float, ? extends Character> mappingFunction) {
        return FloatCharMap.super.computeIfAbsent(key, mappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(float, FloatCharBiFunction)
     */
    @Deprecated
    default Character computeIfPresent(Float key, @NotNull BiFunction<? super Float, ? super Character, ? extends Character> remappingFunction) {
        return FloatCharMap.super.computeIfPresent(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(float, FloatCharBiFunction)
     */
    @Deprecated
    default Character compute(Float key, @NotNull BiFunction<? super Float, ? super Character, ? extends Character> remappingFunction) {
        return FloatCharMap.super.compute(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(float, char, CharCharBiFunction)
     */
    @Deprecated
    default Character merge(Float key, @NotNull Character value, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> remappingFunction) {
        return FloatCharMap.super.merge(key, value, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(float, CharUnaryOperator)
     */
    @Deprecated
    default Character update(Float key, @NotNull Function<? super Character, ? extends Character> updateFunction) {
        return FloatCharMap.super.update(key, updateFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(float, FloatCharBiFunction, CharCharBiFunction)
     */
    @Deprecated
    default Character remapping(Float key, @NotNull BiFunction<? super Float, ? super Character, ? extends Float> remappingFunction, @NotNull BiFunction<? super Character, ? super Character, ? extends Character> mergeFunction) {
        return FloatCharMap.super.remapping(key, remappingFunction, mergeFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(float, float)
     */
    @Deprecated
    default boolean swapAt(Float from, Float to) {
        return FloatCharMap.super.swapAt(from, to);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(FloatCharBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Float, ? super Character> action) {
        FloatCharMap.super.forEach(action);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(FloatCharBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Float, ? super Character, ? extends Character> function) {
        FloatCharMap.super.replaceAll(function);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(FloatCharBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Float, ? super Character> filter) {
        return FloatCharMap.super.removeIf(filter);
    }
}
