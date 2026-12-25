package io.github.shiozakanaptr.acext.api.collection.objecttype;

import io.github.shiozakanaptr.acext.api.collection.ConcurrentMapExt;
import io.github.shiozakanaptr.acext.util.function.objecttype.*;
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
public interface ObjFloatConcurrentMap<K> extends ObjFloatMap<K>, ConcurrentMapExt<K, Float> {
    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(Object, float)
     */
    @Deprecated
    default Float getOrDefault(Object key, @NotNull Float defaultValue) {
        return ObjFloatMap.super.getOrDefault(key, defaultValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(K, float)
     */
    @Deprecated
    default Float putIfAbsent(K key, Float value) {
        return ObjFloatMap.super.putIfAbsent(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(K, float)
     */
    @Deprecated
    default Float getAndAdd(K key, Float delta) {
        return ObjFloatMap.super.getAndAdd(key, delta);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(Object, float)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        return ObjFloatMap.super.remove(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(K, float)
     */
    @Deprecated
    default Float replace(K key, Float value) {
        return ObjFloatMap.super.replace(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(K, float, float)
     */
    @Deprecated
    default boolean replace(K key, Float oldValue, Float newValue) {
        return ObjFloatMap.super.replace(key, oldValue, newValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsentRaw(K, Function)
     */
    @Deprecated
    default Float computeIfAbsent(K key, @NotNull Function<? super K, ? extends Float> mappingFunction) {
        return ObjFloatMap.super.computeIfAbsent(key, mappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(K, ObjFloatBiFunction)
     */
    @Deprecated
    default Float computeIfPresent(K key, @NotNull BiFunction<? super K, ? super Float, ? extends Float> remappingFunction) {
        return ObjFloatMap.super.computeIfPresent(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(K, ObjFloatBiFunction)
     */
    @Deprecated
    default Float compute(K key, @NotNull BiFunction<? super K, ? super Float, ? extends Float> remappingFunction) {
        return ObjFloatMap.super.compute(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(K, float, FloatFloatBiFunction)
     */
    @Deprecated
    default Float merge(K key, @NotNull Float value, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> remappingFunction) {
        return ObjFloatMap.super.merge(key, value, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(K, FloatUnaryOperator)
     */
    @Deprecated
    default Float update(K key, @NotNull Function<? super Float, ? extends Float> updateFunction) {
        return ObjFloatMap.super.update(key, updateFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(K, ObjFloatBiFunction, FloatFloatBiFunction)
     */
    @Deprecated
    default Float remapping(K key, @NotNull BiFunction<? super K, ? super Float, ? extends K> remappingFunction, @NotNull BiFunction<? super Float, ? super Float, ? extends Float> mergeFunction) {
        return ObjFloatMap.super.remapping(key, remappingFunction, mergeFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(K, K)
     */
    @Deprecated
    default boolean swapAt(K from, K to) {
        return ConcurrentMapExt.super.swapAt(from, to);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ObjFloatBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super K, ? super Float> action) {
        ObjFloatMap.super.forEach(action);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ObjFloatBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super K, ? super Float, ? extends Float> function) {
        ObjFloatMap.super.replaceAll(function);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ObjFloatBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super K, ? super Float> filter) {
        return ObjFloatMap.super.removeIf(filter);
    }
}
