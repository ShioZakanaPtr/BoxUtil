package io.github.shiozakanaptr.acext.api.collection.shorttype;

import io.github.shiozakanaptr.acext.api.collection.SetExt;
import io.github.shiozakanaptr.acext.util.function.shorttype.ShortPredicate;
import io.github.shiozakanaptr.acext.util.function.shorttype.ShortFunction;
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
public interface ShortSet extends SetExt<Short>, ShortCollection, ShortPredicate {
    default boolean test(short element) {
        return this.contains(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(short)
     */
    @Deprecated
    default boolean test(Short element) {
        return SetExt.super.test(element);
    }

    boolean contains(short element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(short)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Short)) return false;
        return this.contains(((Short) element).shortValue());
    }

    boolean add(short element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(short)
     */
    @Deprecated
    default boolean add(Short element) {
        return this.add(element.shortValue());
    }

    boolean removeElement(short element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(short)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Short)) return false;
        return this.removeElement(((Short) element).shortValue());
    }

    boolean remapping(short element, @NotNull ShortFunction<? extends Short> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(short, ShortFunction)
     */
    @Deprecated
    default boolean remapping(Short element, @NotNull Function<? super Short, ? extends Short> remappingFunction) {
        if (element == null) return false;
        return this.remapping(element.shortValue(), (short l_t) -> remappingFunction.apply(l_t));
    }

    @NotNull
    ShortIterator iterator();

    @NotNull
    ShortSpliterator spliterator();

}
