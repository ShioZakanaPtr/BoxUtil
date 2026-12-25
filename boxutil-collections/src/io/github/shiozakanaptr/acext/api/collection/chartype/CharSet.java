package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.SetExt;
import io.github.shiozakanaptr.acext.util.function.chartype.CharPredicate;
import io.github.shiozakanaptr.acext.util.function.chartype.CharFunction;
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
public interface CharSet extends SetExt<Character>, CharCollection, CharPredicate {
    default boolean test(char element) {
        return this.contains(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #test(char)
     */
    @Deprecated
    default boolean test(Character element) {
        return SetExt.super.test(element);
    }

    boolean contains(char element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(char)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Character)) return false;
        return this.contains(((Character) element).charValue());
    }

    boolean add(char element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(char)
     */
    @Deprecated
    default boolean add(Character element) {
        return this.add(element.charValue());
    }

    boolean removeElement(char element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(char)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Character)) return false;
        return this.removeElement(((Character) element).charValue());
    }

    boolean remapping(char element, @NotNull CharFunction<? extends Character> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(char, CharFunction)
     */
    @Deprecated
    default boolean remapping(Character element, @NotNull Function<? super Character, ? extends Character> remappingFunction) {
        if (element == null) return false;
        return this.remapping(element.charValue(), (char l_t) -> remappingFunction.apply(l_t));
    }

    @NotNull
    CharIterator iterator();

    @NotNull
    CharSpliterator spliterator();

}
