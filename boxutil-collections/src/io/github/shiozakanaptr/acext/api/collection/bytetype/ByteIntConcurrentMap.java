package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.ConcurrentMapExt;
import io.github.shiozakanaptr.acext.util.function.bytetype.*;
import io.github.shiozakanaptr.acext.util.function.inttype.*;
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
public interface ByteIntConcurrentMap extends ByteIntMap, ConcurrentMapExt<Byte, Integer> {
    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(byte, int)
     */
    @Deprecated
    default Integer getOrDefault(Object key, Integer defaultValue) {
        return ByteIntMap.super.getOrDefault(key, defaultValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(byte, int)
     */
    @Deprecated
    default Integer putIfAbsent(Byte key, Integer value) {
        return ByteIntMap.super.putIfAbsent(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(byte, int)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        return ByteIntMap.super.remove(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, int)
     */
    @Deprecated
    default Integer replace(Byte key, Integer value) {
        return ByteIntMap.super.replace(key, value);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(byte, int, int)
     */
    @Deprecated
    default boolean replace(Byte key, Integer oldValue, Integer newValue) {
        return ByteIntMap.super.replace(key, oldValue, newValue);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(byte, ByteFunction)
     */
    @Deprecated
    default Integer computeIfAbsent(Byte key, @NotNull Function<? super Byte, ? extends Integer> mappingFunction) {
        return ByteIntMap.super.computeIfAbsent(key, mappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(byte, ByteIntBiFunction)
     */
    @Deprecated
    default Integer computeIfPresent(Byte key, @NotNull BiFunction<? super Byte, ? super Integer, ? extends Integer> remappingFunction) {
        return ByteIntMap.super.computeIfPresent(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(byte, ByteIntBiFunction)
     */
    @Deprecated
    default Integer compute(Byte key, @NotNull BiFunction<? super Byte, ? super Integer, ? extends Integer> remappingFunction) {
        return ByteIntMap.super.compute(key, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(byte, int, IntIntBiFunction)
     */
    @Deprecated
    default Integer merge(Byte key, @NotNull Integer value, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
        return ByteIntMap.super.merge(key, value, remappingFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(byte, IntUnaryOperator)
     */
    @Deprecated
    default Integer update(Byte key, @NotNull Function<? super Integer, ? extends Integer> updateFunction) {
        return ByteIntMap.super.update(key, updateFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(byte, ByteIntBiFunction, IntIntBiFunction)
     */
    @Deprecated
    default Integer remapping(Byte key, @NotNull BiFunction<? super Byte, ? super Integer, ? extends Byte> remappingFunction, @NotNull BiFunction<? super Integer, ? super Integer, ? extends Integer> mergeFunction) {
        return ByteIntMap.super.remapping(key, remappingFunction, mergeFunction);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(byte, byte)
     */
    @Deprecated
    default boolean swapAt(Byte from, Byte to) {
        return ByteIntMap.super.swapAt(from, to);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(ByteIntBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Byte, ? super Integer> action) {
        ByteIntMap.super.forEach(action);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(ByteIntBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Byte, ? super Integer, ? extends Integer> function) {
        ByteIntMap.super.replaceAll(function);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(ByteIntBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Byte, ? super Integer> filter) {
        return ByteIntMap.super.removeIf(filter);
    }
}
