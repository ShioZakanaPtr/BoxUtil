package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.ConcurrentMapExt;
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
public interface FloatFloatConcurrentMap extends FloatFloatMap, ConcurrentMapExt<Float, Float> {
    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(float, float)
     */
    @Deprecated
    default Float getOrDefault(Object key, Float defaultValue) {
        return FloatFloatMap.super.getOrDefault(key, defaultValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(float, float)
     */
    @Deprecated
    default Float putIfAbsent(Float key, Float value) {
        return FloatFloatMap.super.putIfAbsent(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(float, float)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        return FloatFloatMap.super.remove(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, float)
     */
    @Deprecated
    default Float replace(Float key, Float value) {
        return FloatFloatMap.super.replace(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(float, float, float)
     */
    @Deprecated
    default boolean replace(Float key, Float oldValue, Float newValue) {
        return FloatFloatMap.super.replace(key, oldValue, newValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(float, FloatFunction)
     */
    @Deprecated
    default Float computeIfAbsent(Float key, @NotNull Function<? super Float, ? extends Float> mappingFunction) {
        return FloatFloatMap.super.computeIfAbsent(key, mappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float computeIfPresent(Float key, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return FloatFloatMap.super.computeIfPresent(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float compute(Float key, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return FloatFloatMap.super.compute(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(float, float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float merge(Float key, @NotNull Float value, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return FloatFloatMap.super.merge(key, value, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(float, FloatUnaryOperator)
     */
    @Deprecated
    default Float update(Float key, @NotNull Function<? super Float, ? extends Float> updateFunction) {
        return FloatFloatMap.super.update(key, updateFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(float, FloatFloatBiFunction, FloatFloatBiFunction)
     */
    @Deprecated
    default Float remapping(Float key, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> mergeFunction) {
        return FloatFloatMap.super.remapping(key, remappingFunction, mergeFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(float, float)
     */
    @Deprecated
    default boolean swapAt(Float from, Float to) {
        return FloatFloatMap.super.swapAt(from, to);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(FloatFloatBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Float, ? super Float> action) {
        FloatFloatMap.super.forEach(action);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(FloatFloatBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Float, ? super Float, ? extends Float> function) {
        FloatFloatMap.super.replaceAll(function);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(FloatFloatBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Float, ? super Float> filter) {
        return FloatFloatMap.super.removeIf(filter);
    }
}
