package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.CollectionExt;

import io.github.shiozakanaptr.acext.util.function.longtype.LongPredicate;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Type specialization interface.
 *
 * @see CollectionExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface LongCollection extends CollectionExt<Long>, LongIterable {
    boolean contains(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(long)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Long)) return false;
        return this.contains(((Long) element).longValue());
    }

    boolean add(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(long)
     */
    @Deprecated
    default boolean add(Long element) {
        return this.add(element.longValue());
    }

    boolean removeElement(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(long)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Long)) return false;
        return this.removeElement(((Long) element).longValue());
    }

    default boolean removeIf(@NotNull LongPredicate filter) {
        boolean removed = false;
        final LongIterator each = this.iterator();
        while (each.hasNext()) {
            if (filter.test(each.nextLong())) {
                each.remove();
                removed = true;
            }
        }
        return removed;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(LongPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull Predicate<? super Long> filter) {
        return this.removeIf((long l_t) -> filter.test(l_t));
    }

    default boolean addAll(@NotNull long[] elements) {
        boolean result = false;
        for (long element : elements) {
            result |= this.add(element);
        }
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addAll(long[])
     */
    @Deprecated
    default <T extends Long> boolean addAll(@NotNull T[] elements) {
        return CollectionExt.super.addAll(elements);
    }

    default boolean addAll(@NotNull long[] elements, int srcIndex, int length) {
        boolean result = false;
        for (int i = srcIndex, limit = srcIndex + length; i < limit; i++) {
            result |= this.add(elements[i]);
        }
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addAll(long[], int, int)
     */
    @Deprecated
    default <T extends Long> boolean addAll(@NotNull T[] elements, int srcIndex, int length) {
        return CollectionExt.super.addAll(elements, srcIndex, length);
    }

    @NotNull
    LongIterator iterator();

    @NotNull
    LongSpliterator spliterator();

    @NotNull
    long[] toArrayRaw();

    @NotNull
    long[] toArray(@NotNull long[] array);

    @NotNull
    default LongStream streamRaw() {
        return StreamSupport.longStream(this.spliterator(), false);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #streamRaw()
     */
    @Deprecated
    @NotNull
    default Stream<Long> stream() {
        return CollectionExt.super.stream();
    }

    @NotNull
    default LongStream parallelStreamRaw() {
        return StreamSupport.longStream(this.spliterator(), true);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #parallelStreamRaw()
     */
    @Deprecated
    @NotNull
    default Stream<Long> parallelStream() {
        return CollectionExt.super.parallelStream();
    }
}
