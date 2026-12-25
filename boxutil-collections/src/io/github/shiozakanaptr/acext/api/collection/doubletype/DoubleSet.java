package io.github.shiozakanaptr.acext.api.collection.doubletype;

import io.github.shiozakanaptr.acext.api.collection.SetExt;
import io.github.shiozakanaptr.acext.util.function.doubletype.DoublePredicate;
import io.github.shiozakanaptr.acext.util.function.doubletype.DoubleFunction;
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
public interface DoubleSet extends SetExt<Double>, DoubleCollection, DoublePredicate {
    default boolean test(double element) {
        return this.contains(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(double)
     */
    @Deprecated
    default boolean test(Double element) {
        return SetExt.super.test(element);
    }

    boolean contains(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(double)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Double)) return false;
        return this.contains(((Double) element).doubleValue());
    }

    boolean add(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(double)
     */
    @Deprecated
    default boolean add(Double element) {
        return this.add(element.doubleValue());
    }

    boolean removeElement(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(double)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Double)) return false;
        return this.removeElement(((Double) element).doubleValue());
    }

    boolean remapping(double element, @NotNull DoubleFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(double, DoubleFunction)
     */
    @Deprecated
    default boolean remapping(Double element, @NotNull Function<? super Double, ? extends Double> remappingFunction) {
        if (element == null) return false;
        return this.remapping(element.doubleValue(), (double l_t) -> remappingFunction.apply(l_t));
    }

    @NotNull
    DoubleIterator iterator();

    @NotNull
    DoubleSpliterator spliterator();

}
