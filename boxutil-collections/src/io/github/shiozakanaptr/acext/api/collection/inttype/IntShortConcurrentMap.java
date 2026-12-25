package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.ConcurrentMapExt;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface IntShortConcurrentMap extends IntShortMap, ConcurrentMapExt<Integer, Short> {
    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(int, short)
     */
    @Deprecated
    default Short getOrDefault(Object key, @NotNull Short defaultValue) {
        return IntShortMap.super.getOrDefault(key, defaultValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(int, short)
     */
    @Deprecated
    default Short putIfAbsent(Integer key, Short value) {
        return IntShortMap.super.putIfAbsent(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(int, short)
     */
    @Deprecated
    default Short getAndAdd(Integer key, Short delta) {
        return IntShortMap.super.getAndAdd(key, delta);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(int, short)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        return IntShortMap.super.remove(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, short)
     */
    @Deprecated
    default Short replace(Integer key, Short value) {
        return IntShortMap.super.replace(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, short, short)
     */
    @Deprecated
    default boolean replace(Integer key, Short oldValue, Short newValue) {
        return IntShortMap.super.replace(key, oldValue, newValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(int, IntFunction)
     */
    @Deprecated
    default Short computeIfAbsent(Integer key, @NotNull Function<? super Integer, ? extends Short> mappingFunction) {
        return IntShortMap.super.computeIfAbsent(key, mappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(int, IntShortBiFunction)
     */
    @Deprecated
    default Short computeIfPresent(Integer key, @NotNull BiFunction<? super Integer, ? super Short, ? extends Short> remappingFunction) {
        return IntShortMap.super.computeIfPresent(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, IntShortBiFunction)
     */
    @Deprecated
    default Short compute(Integer key, @NotNull BiFunction<? super Integer, ? super Short, ? extends Short> remappingFunction) {
        return IntShortMap.super.compute(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(int, short, ShortShortBiFunction)
     */
    @Deprecated
    default Short merge(Integer key, @NotNull Short value, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> remappingFunction) {
        return IntShortMap.super.merge(key, value, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, ShortUnaryOperator)
     */
    @Deprecated
    default Short update(Integer key, @NotNull Function<? super Short, ? extends Short> updateFunction) {
        return IntShortMap.super.update(key, updateFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, IntShortBiFunction, ShortShortBiFunction)
     */
    @Deprecated
    default Short remapping(Integer key, @NotNull BiFunction<? super Integer, ? super Short, ? extends Integer> remappingFunction, @NotNull BiFunction<? super Short, ? super Short, ? extends Short> mergeFunction) {
        return IntShortMap.super.remapping(key, remappingFunction, mergeFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(int, int)
     */
    @Deprecated
    default boolean swapAt(Integer from, Integer to) {
        return IntShortMap.super.swapAt(from, to);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(IntShortBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Integer, ? super Short> action) {
        IntShortMap.super.forEach(action);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(IntShortBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Integer, ? super Short, ? extends Short> function) {
        IntShortMap.super.replaceAll(function);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(IntShortBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Integer, ? super Short> filter) {
        return IntShortMap.super.removeIf(filter);
    }
}
