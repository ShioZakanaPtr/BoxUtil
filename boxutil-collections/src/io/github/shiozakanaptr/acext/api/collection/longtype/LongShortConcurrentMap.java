package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.ConcurrentMapExt;
import io.github.shiozakanaptr.acext.util.function.longtype.*;
import io.github.shiozakanaptr.acext.util.function.shorttype.*;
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
public interface LongShortConcurrentMap extends LongShortMap, ConcurrentMapExt<Long, Short> {
    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(long, short)
     */
    @Deprecated
    default Short getOrDefault(Object key, @NotNull Short defaultValue) {
        return LongShortMap.super.getOrDefault(key, defaultValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(long, short)
     */
    @Deprecated
    default Short putIfAbsent(Long key, Short value) {
        return LongShortMap.super.putIfAbsent(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(long, short)
     */
    @Deprecated
    default Short getAndAdd(Long key, Short delta) {
        return LongShortMap.super.getAndAdd(key, delta);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(long, short)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        return LongShortMap.super.remove(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, short)
     */
    @Deprecated
    default Short replace(Long key, Short value) {
        return LongShortMap.super.replace(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(long, short, short)
     */
    @Deprecated
    default boolean replace(Long key, Short oldValue, Short newValue) {
        return LongShortMap.super.replace(key, oldValue, newValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(long, LongFunction)
     */
    @Deprecated
    default Short computeIfAbsent(Long key, @NotNull Function<? super Long, ? extends Short> mappingFunction) {
        return LongShortMap.super.computeIfAbsent(key, mappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(long, LongShortBiFunction)
     */
    @Deprecated
    default Short computeIfPresent(Long key, @NotNull BiFunction<? super Long, ? super Short, ? extends Short> remappingFunction) {
        return LongShortMap.super.computeIfPresent(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(long, LongShortBiFunction)
     */
    @Deprecated
    default Short compute(Long key, @NotNull BiFunction<? super Long, ? super Short, ? extends Short> remappingFunction) {
        return LongShortMap.super.compute(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(long, short, ShortShortBiFunction)
     */
    @Deprecated
    default Short merge(Long key, @NotNull Short value, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> remappingFunction) {
        return LongShortMap.super.merge(key, value, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(long, ShortUnaryOperator)
     */
    @Deprecated
    default Short update(Long key, @NotNull Function<? super Short, ? extends Short> updateFunction) {
        return LongShortMap.super.update(key, updateFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, LongShortBiFunction, ShortShortBiFunction)
     */
    @Deprecated
    default Short remapping(Long key, @NotNull BiFunction<? super Long, ? super Short, ? extends Long> remappingFunction, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> mergeFunction) {
        return LongShortMap.super.remapping(key, remappingFunction, mergeFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(long, long)
     */
    @Deprecated
    default boolean swapAt(Long from, Long to) {
        return LongShortMap.super.swapAt(from, to);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(LongShortBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Long, ? super Short> action) {
        LongShortMap.super.forEach(action);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongShortBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Long, ? super Short, ? extends Short> function) {
        LongShortMap.super.replaceAll(function);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongShortBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Long, ? super Short> filter) {
        return LongShortMap.super.removeIf(filter);
    }
}
