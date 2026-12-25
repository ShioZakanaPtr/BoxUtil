package io.github.shiozakanaptr.acext.api.collection.floattype;

import io.github.shiozakanaptr.acext.api.collection.SetExt;
import io.github.shiozakanaptr.acext.util.function.floattype.FloatPredicate;
import io.github.shiozakanaptr.acext.util.function.floattype.FloatFunction;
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
public interface FloatSet extends SetExt<Float>, FloatCollection, FloatPredicate {
    default boolean test(float element) {
        return this.contains(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(float)
     */
    @Deprecated
    default boolean test(Float element) {
        return SetExt.super.test(element);
    }

    boolean contains(float element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(float)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Float)) return false;
        return this.contains(((Float) element).floatValue());
    }

    boolean add(float element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(float)
     */
    @Deprecated
    default boolean add(Float element) {
        return this.add(element.floatValue());
    }

    boolean removeElement(float element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(float)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Float)) return false;
        return this.removeElement(((Float) element).floatValue());
    }

    boolean remapping(float element, @NotNull FloatFunction<? extends Float> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(float, FloatFunction)
     */
    @Deprecated
    default boolean remapping(Float element, @NotNull Function<? super Float, ? extends Float> remappingFunction) {
        if (element == null) return false;
        return this.remapping(element.floatValue(), (float l_t) -> remappingFunction.apply(l_t));
    }

    @NotNull
    FloatIterator iterator();

    @NotNull
    FloatSpliterator spliterator();

}
