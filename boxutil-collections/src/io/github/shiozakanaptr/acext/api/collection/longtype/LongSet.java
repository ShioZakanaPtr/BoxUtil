package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.SetExt;
import io.github.shiozakanaptr.acext.util.function.longtype.LongPredicate;
import io.github.shiozakanaptr.acext.util.function.longtype.LongFunction;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.function.Function;

/**
 * Type specialization class.
 *
 * @see SetExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface LongSet extends SetExt<Long>, LongCollection, LongPredicate {
    default boolean test(long element) {
        return this.contains(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(long)
     */
    @Deprecated
    default boolean test(Long element) {
        return SetExt.super.test(element);
    }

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

    boolean remapping(long element, @NotNull LongFunction<? extends Long> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(long, LongFunction)
     */
    @Deprecated
    default boolean remapping(Long element, @NotNull Function<? super Long, ? extends Long> remappingFunction) {
        if (element == null) return false;
        return this.remapping(element.longValue(), (long l_t) -> remappingFunction.apply(l_t));
    }

    @NotNull
    LongIterator iterator();

    @NotNull
    LongSpliterator spliterator();

}
