package io.github.shiozakanaptr.acext.api.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.SetExt;
import io.github.shiozakanaptr.acext.util.function.bytetype.BytePredicate;
import io.github.shiozakanaptr.acext.util.function.bytetype.ByteFunction;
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
public interface ByteSet extends SetExt<Byte>, ByteCollection, BytePredicate {
    default boolean test(byte element) {
        return this.contains(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(byte)
     */
    @Deprecated
    default boolean test(Byte element) {
        return SetExt.super.test(element);
    }

    boolean contains(byte element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(byte)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Byte)) return false;
        return this.contains(((Byte) element).byteValue());
    }

    boolean add(byte element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(byte)
     */
    @Deprecated
    default boolean add(Byte element) {
        return this.add(element.byteValue());
    }

    boolean removeElement(byte element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(byte)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Byte)) return false;
        return this.removeElement(((Byte) element).byteValue());
    }

    boolean remapping(byte element, @NotNull ByteFunction<? extends Byte> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(byte, ByteFunction)
     */
    @Deprecated
    default boolean remapping(Byte element, @NotNull Function<? super Byte, ? extends Byte> remappingFunction) {
        if (element == null) return false;
        return this.remapping(element.byteValue(), (byte l_t) -> remappingFunction.apply(l_t));
    }

    @NotNull
    ByteIterator iterator();

    @NotNull
    ByteSpliterator spliterator();

}
