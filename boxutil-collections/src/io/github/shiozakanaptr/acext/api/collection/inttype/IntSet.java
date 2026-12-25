package io.github.shiozakanaptr.acext.api.collection.inttype;

import io.github.shiozakanaptr.acext.api.collection.SetExt;
import io.github.shiozakanaptr.acext.util.function.inttype.IntPredicate;
import io.github.shiozakanaptr.acext.util.function.inttype.IntFunction;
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
public interface IntSet extends SetExt<Integer>, IntCollection, IntPredicate {
    default boolean test(int element) {
        return this.contains(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(int)
     */
    @Deprecated
    default boolean test(Integer element) {
        return SetExt.super.test(element);
    }

    boolean contains(int element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(int)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Integer)) return false;
        return this.contains(((Integer) element).intValue());
    }

    boolean add(int element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(int)
     */
    @Deprecated
    default boolean add(Integer element) {
        return this.add(element.intValue());
    }

    boolean removeElement(int element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(int)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Integer)) return false;
        return this.removeElement(((Integer) element).intValue());
    }

    boolean remapping(int element, @NotNull IntFunction<? extends Integer> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(int, IntFunction)
     */
    @Deprecated
    default boolean remapping(Integer element, @NotNull Function<? super Integer, ? extends Integer> remappingFunction) {
        if (element == null) return false;
        return this.remapping(element.intValue(), (int l_t) -> remappingFunction.apply(l_t));
    }

    @NotNull
    IntIterator iterator();

    @NotNull
    IntSpliterator spliterator();

}
