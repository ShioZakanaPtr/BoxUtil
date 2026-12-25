package io.github.shiozakanaptr.acext.api.collection;

import io.github.shiozakanaptr.acext.util.function.inttype.IntFunction;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A {@link List} extension that adds additional list operations on top of
 * the standard {@link List} contract and shares {@link Container} with list
 * implementations so that capacity and resizing can be controlled uniformly.
 *
 * <p><b>Null handling:</b> Typically, when an element is of a specific
 * primitive type defined by the implementation, {@code null} cannot be
 * represented. In that case the strict bit pattern of the integral value
 * {@code 0} and of the floating-point value {@code +0.0} is used to represent
 * {@code null}, as the annotation
 * {@link io.github.shiozakanaptr.acext.annotation.NotBinaryZero} shown. All
 * other values remain ordinary non-null values. Concrete implementations may
 * impose additional restrictions; consult their documentation.
 *
 * @param <E> the type of elements maintained by this list
 *
 * @see List
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface ListExt<E> extends List<E>, OrderedCollection<E>, IntFunction<E>, Container {
    /**
     * Returns the element at the specified position in this list.
     *
     * <p>The default implementation delegates to {@link #get(int)}.
     *
     * @param index index of the element to return
     * @return the element at the specified position in this list
     * @throws IndexOutOfBoundsException if the index is out of range
     *         ({@code index < 0 || index >= size()})
     */
    default E apply(int index) {
        return this.get(index);
    }

    // For compatibility
    default E getFirst() {
        return this.get(0);
    }

    // For compatibility
    default E getLast() {
        return this.get(this.size() - 1);
    }

    // For compatibility
    default void addFirst(E element) {
        this.add(0, element);
    }

    // For compatibility
    default void addLast(E element) {
        this.add(element);
    }

    /**
     * Removes the element at the specified position in this list (optional
     * operation).  Shifts any subsequent elements to the left (subtracts one
     * from their indices).  Returns the element that was removed from the list.
     *
     * <p>This method is named {@code removeAt} rather than {@code remove} on
     * purpose, so that removal <em>by position</em> can never be confused with
     * removal <em>by value</em>:
     *
     * <ul>
     *   <li>If the element type {@code E} is {@link Integer}, a call such as
     *       {@code list.remove(1)} silently resolves to
     *       {@code E remove(int index)} instead of
     *       {@link #remove(Object) boolean remove(Object)}, because the
     *       {@code int} overload is more specific than the {@code Object}
     *       overload.  Code that was intended to remove the <em>value</em>
     *       {@code 1} therefore removes the <em>element at index</em> {@code 1}
     *       instead.  The mistake is invisible to the compiler and typically
     *       surfaces only as corrupted data at run time.</li>
     *
     *   <li>If this interface is specialized over a primitive type (for example
     *       an {@code IntList}), or over a boxed type in a way that exposes both
     *       {@code remove(int)} and {@code remove(Object)} overloads, the same
     *       accidental overload resolution reappears and cannot be fixed by the
     *       caller without an explicit cast to the boxed or primitive type.
     *       Using a distinct, unambiguous name for positional removal avoids the
     *       problem uniformly across all specializations.</li>
     * </ul>
     *
     * <p>Callers should therefore always use this method for positional removal,
     * and should use {@link #remove(Object)} for removal by value.  The
     * deprecated {@link #remove(int)} method exists only for source compatibility
     * and should not be called.
     *
     * @param index index of the element to be removed
     * @return the element previously at the specified position
     * @throws UnsupportedOperationException if the {@code removeAt} operation is
     *         not supported by this list
     * @throws IndexOutOfBoundsException if the index is out of range
     *         ({@code index < 0 || index >= size()})
     * @see #remove(Object)
     */
    E removeAt(int index);

    /**
     * Removes the element at the specified position in this list (optional
     * operation).  Shifts any subsequent elements to the left (subtracts one
     * from their indices).  Returns the element that was removed from the list.
     *
     * <p>This method is implemented as {@code return this.removeAt(index);}.
     *
     * @param index index of the element to be removed
     * @return the element previously at the specified position
     * @throws UnsupportedOperationException if the {@code remove} operation is
     *         not supported by this list
     * @throws IndexOutOfBoundsException if the index is out of range
     *         ({@code index < 0 || index >= size()})
     * @see #removeAt(int)
     * @deprecated This method is ambiguous with
     *             {@link #remove(Object) remove(Object)}.  When the element type
     *             {@code E} is {@link Integer}, an invocation such as
     *             {@code list.remove(1)} is resolved to this overload, i.e. it
     *             removes the element at <em>index</em> {@code 1} rather than the
     *             element whose <em>value</em> is {@code 1}, and the error goes
     *             undetected at compile time.  The same hazard could arise in
     *             interfaces specialized over primitive types, where the
     *             {@code int} parameter cannot express both "by index" and
     *             "by value" semantics.  Use {@link #removeAt(int)} for removal
     *             by position, and {@link #remove(Object)} for removal by value.
     */
    @Deprecated
    default E remove(int index) {
        return this.removeAt(index);
    }

    /**
     * Removes a single instance of the specified element from this list,
     * if it is present (optional operation).
     *
     * <p>More formally, removes an element {@code target} such that
     * {@code Objects.equals(element, target)}, if this list contains one or
     * more such elements. If this list does not contain the element, it is
     * unchanged. Returns {@code true} if this list contained the specified
     * element (or equivalently, if this list changed as a result of the call).
     *
     * <p>This method is implemented as
     * {@code return OrderedCollection.super.remove(element);}, so its behavior is
     * identical to the default implementation inherited from the parent
     * collection extension interface.  It is redeclared here only to attach
     * list-specific documentation and to keep the deprecation notice visible
     * at the point where the overload hazard is most acute.
     *
     * <p><strong>Deprecation note:</strong> This list interface also declares
     * {@link #removeAt(int)} for removal by position and a deprecated
     * {@link #remove(int) remove(int)} overload for source compatibility.
     * When the element type {@code E} is {@link Integer}, an invocation such
     * as {@code list.remove(1)} resolves to {@code remove(int index)} rather
     * than to this method, because the {@code int} overload is more specific
     * than the {@code Object} overload.  Code intended to remove the
     * <em>value</em> {@code 1} therefore removes the <em>element at index</em>
     * {@code 1} instead, and the mistake is invisible to the compiler.  The
     * same hazard can arise in interfaces specialized over primitive types.
     * To keep removal unambiguous across all specializations, callers should
     * use {@link #removeElement(Object)} for removal by value and
     * {@link #removeAt(int)} for removal by position.
     *
     * <p>This method exists only for source compatibility with existing code;
     * new code should call {@link #removeElement(Object)} instead.
     *
     * @param element element to be removed from this list, if present
     * @return {@code true} if this list contained the specified element
     *         (or equivalently, if this list changed as a result of the call)
     * @throws UnsupportedOperationException if the {@code removeElement}
     *         operation is not supported by this list
     * @see #removeElement(Object)
     * @see #removeAt(int)
     * @see #remove(int)
     * @see OrderedCollection#remove(Object)
     * @deprecated This method is ambiguous with {@link #remove(int) remove(int)}
     *             when the element type is {@link Integer}; an invocation such as
     *             {@code list.remove(1)} resolves to removal by position rather
     *             than removal by value, and the error goes undetected at compile
     *             time.  Use {@link #removeElement(Object)} for removal by value.
     */
    @Deprecated
    default boolean remove(Object element) {
        return OrderedCollection.super.remove(element);
    }

    // For compatibility
    default E removeFirst() {
        return this.removeAt(0);
    }

    // For compatibility
    default E removeLast() {
        return this.removeAt(this.size() - 1);
    }

    /**
     * Updates the element at the specified index using the given update
     * function. The current value is obtained from {@code get(index)}; no
     * default value is used. The update function is applied to that current
     * value, and the resulting value is stored at the specified index by
     * {@code set(index, newValue)}.
     *
     * <p>If the update function returns {@code null} and this list permits
     * {@code null} elements, the element at the specified index is set to
     * {@code null}.
     *
     * <p>If the specified index is out of range, {@code get(index)} throws
     * {@link IndexOutOfBoundsException} before the update function is applied.
     *
     * <p>If the update function itself throws an (unchecked) exception, the
     * exception is rethrown, and this list is left unchanged.
     *
     * <p>The update function should not modify this list during computation.
     *
     * @implSpec
     * The default implementation is equivalent to performing the following
     * steps for this list, then returning the resulting value:
     *
     * <pre> {@code
     * E oldValue = get(index);
     * E newValue = updateFunction.apply(oldValue);
     * set(index, newValue);
     * return newValue;
     * }</pre>
     *
     * <p>The default implementation makes no guarantees about synchronization
     * or atomicity properties of this method. Any implementation providing
     * atomicity guarantees must override this method and document its
     * concurrency properties.
     *
     * @param index index of the element to update
     * @param updateFunction the function to compute a new value from the
     *        current value at {@code index}
     * @return the new value stored at the specified index, which may be
     *         {@code null} if this list permits {@code null} elements
     * @throws NullPointerException if {@code updateFunction} is {@code null},
     *         or if the new value is {@code null} and this list does not permit
     *         {@code null} elements
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IndexOutOfBoundsException if the specified index is out of range
     *         ({@code index < 0 || index >= size()})
     * @throws UnsupportedOperationException if the {@code set} operation is not
     *         supported by this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of the new value prevents it from
     *         being stored in this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of the new value
     *         prevents it from being stored in this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default E update(int index, @NotNull Function<? super E, ? extends E> updateFunction) {
        Objects.requireNonNull(updateFunction);

        E oldValue = this.get(index);
        E newValue = updateFunction.apply(oldValue);
        this.set(index, newValue);
        return newValue;
    }

    /**
     * Swaps the elements between this list and the specified list. After this
     * operation, this list contains the elements previously held by the
     * specified list, and the specified list contains the elements previously
     * held by this list. If the specified list is the same as this list, the
     * operation has no effect.
     *
     * <p>For lists of equal size, the element at each index in this list is
     * exchanged with the element at the same index in the specified list, so
     * the relative order of the elements from each list is preserved in the
     * other list. Implementations may support lists of different sizes by
     * exchanging their entire contents and adjusting their sizes, or may
     * require equal sizes and throw {@link IllegalArgumentException}
     * otherwise. The supported size relationship is implementation-specific
     * and should be documented by the implementation.
     *
     * <p>The specified list must be compatible with this list such that all
     * elements can be exchanged without altering their values.
     *
     * <p>Unless {@code source} is this list, this operation is a structural
     * modification. Iterators, spliterators, and other traversal objects
     * previously obtained from either list are considered invalid after this
     * operation; their subsequent behavior is unspecified, and they may throw
     * {@link java.util.ConcurrentModificationException}. For lists, previously
     * obtained {@code subList} views and list iterators may be invalidated or
     * may observe implementation-specific contents after this operation.
     *
     * <p><b>Implementation Note:</b> Implementations may perform the swap by
     * exchanging internal data structures directly instead of transferring
     * elements one by one. In that case, references to internal data obtained
     * through implementation-specific means (if any) may observe the contents
     * now held by the other list, and previously obtained views or iterators
     * may be invalidated. This interface does not specify the identity,
     * validity, or fail-fast behavior of such views, iterators, or internal
     * references after a swap.
     *
     * @implSpec
     * The default implementation always throws
     * {@link UnsupportedOperationException}.
     *
     * @param source the list whose elements are to be exchanged with the
     *        elements of this list
     * @throws NullPointerException if the specified list is {@code null}
     * @throws UnsupportedOperationException if the swap operation is not
     *         supported by this list or the specified list, or this list was
     *         a sub list; an implementation that performs the swap using basic
     *         mutation operations may also throw if those operations are
     *         unsupported
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of an element in the specified
     *         list prevents it from being stored in this list, or vice versa
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of an element in the
     *         specified list prevents it from being stored in this list, or
     *         vice versa, or if the sizes of the lists are incompatible with
     *         the implementation's swap operation
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default void swap(@NotNull List<E> source) {
        throw new UnsupportedOperationException();
    }

    /**
     * Swaps the elements at the specified positions in this list. After this
     * operation, the element previously at {@code fromIndex} is located at
     * {@code toIndex}, and the element previously at {@code toIndex} is located
     * at {@code fromIndex}. If {@code fromIndex == toIndex}, this operation has
     * no effect.
     *
     * <p>This operation does not change the size of this list.
     *
     * @implSpec
     * The default implementation is equivalent to performing the following
     * steps for this list:
     *
     * <pre> {@code
     * E left = get(fromIndex);
     * E right = get(toIndex);
     * set(toIndex, left);
     * set(fromIndex, right);
     * }</pre>
     *
     * @param fromIndex the index of one element to be swapped
     * @param toIndex the index of the other element to be swapped
     * @throws IndexOutOfBoundsException if either {@code fromIndex} or
     *         {@code toIndex} is out of range
     *         ({@code fromIndex < 0 || fromIndex >= size() ||
     *         toIndex < 0 || toIndex >= size()})
     * @throws UnsupportedOperationException if the {@code set} operation is not
     *         supported by this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default void swapAt(int fromIndex, int toIndex) {
        E left = this.get(fromIndex);
        E right = this.get(toIndex);
        this.set(fromIndex, right);
        this.set(toIndex, left);
    }

    /**
     * Removes the elements in the right-open interval
     * {@code [fromIndex, toIndex)} from this list. Any subsequent elements are
     * shifted to the left, and the size of this list is decreased by
     * {@code toIndex - fromIndex}. If {@code fromIndex == toIndex}, this
     * operation has no effect.
     *
     * <p>Unless the interval is empty, this operation is a structural
     * modification. Iterators and other traversal objects previously obtained
     * from this list are considered invalid after this operation; their
     * subsequent behavior is unspecified, and they may throw
     * {@link java.util.ConcurrentModificationException}.
     *
     * @param fromIndex the inclusive lower bound of the range to erase
     * @param toIndex the exclusive upper bound of the range to erase
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0} or
     *         {@code toIndex > size()}
     * @throws IllegalArgumentException if {@code fromIndex > toIndex}
     * @throws UnsupportedOperationException if the {@code remove} operation is
     *         not supported by this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default void erase(int fromIndex, int toIndex) {
        ListIterator<E> it = this.listIterator(fromIndex);
        while (it.hasNext() && it.previousIndex() < (toIndex - 1)) {
            it.next();
            it.remove();
        }
    }

    /**
     * Performs the given action for each element in the right-open interval
     * {@code [fromIndex, toIndex)}. For each element {@code e} in the interval,
     * {@code action.accept(e)} is invoked. If {@code fromIndex == toIndex},
     * this operation has no effect.
     *
     * <p>This operation does not change the size of this list by itself. The
     * action should not modify this list during computation; if it does, the
     * behavior of this operation is unspecified.
     *
     * <p>If the action itself throws an (unchecked) exception, the exception is
     * rethrown, and the action is not invoked for the remaining elements in the
     * interval. Any elements already processed are not rolled back.
     *
     * @implNote
     * Implementations may invoke the action for the elements in any order
     * within the specified interval, provided that the action is invoked exactly
     * once for each element in the interval.
     *
     * @param fromIndex the inclusive lower bound of the range to process
     * @param toIndex the exclusive upper bound of the range to process
     * @param action the action to be performed for each element in the range
     * @throws NullPointerException if {@code action} is {@code null}
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0} or
     *         {@code toIndex > size()}
     * @throws IllegalArgumentException if {@code fromIndex > toIndex}
     */
    default void forEach(int fromIndex, int toIndex, @NotNull Consumer<? super E> action) {
        ListIterator<E> it = this.listIterator(fromIndex);
        while (it.hasNext() && it.previousIndex() < (toIndex - 1)) {
            action.accept(it.next());
        }
    }

    /**
     * Replaces each element in the right-open interval
     * {@code [fromIndex, toIndex)} with the result of applying the specified
     * operator to that element. For each element {@code e} in the interval, the
     * new value is {@code operator.apply(e)}. If the operator returns
     * {@code null} and this list permits {@code null} elements, the element is
     * replaced with {@code null}; the element is not removed. If
     * {@code fromIndex == toIndex}, this operation has no effect.
     *
     * <p>This operation does not change the size of this list.
     *
     * <p>If the operator itself throws an (unchecked) exception, the exception
     * is rethrown, and this list is left unchanged for the elements not yet
     * processed. The operator should not modify this list during computation.
     *
     * @implNote
     * Implementations may apply the operator to the elements in any order
     * within the specified interval, provided that each element in the interval
     * is replaced exactly once by the result of applying the operator to its
     * original value.
     *
     * @param fromIndex the inclusive lower bound of the range to replace
     * @param toIndex the exclusive upper bound of the range to replace
     * @param operator the function to compute the replacement value for each
     *        element in the range
     * @throws NullPointerException if {@code operator} is {@code null}, or if
     *         the operator returns {@code null} for some element and this list
     *         does not permit {@code null} elements
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0} or
     *         {@code toIndex > size()}
     * @throws IllegalArgumentException if {@code fromIndex > toIndex}
     * @throws UnsupportedOperationException if the {@code set} operation is not
     *         supported by this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of a replacement value prevents
     *         it from being stored in this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of a replacement value
     *         prevents it from being stored in this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default void replace(int fromIndex, int toIndex, @NotNull Function<? super E, ? extends E> operator) {
        ListIterator<E> it = this.listIterator(fromIndex);
        while (it.hasNext() && it.previousIndex() < (toIndex - 1)) {
            it.set(operator.apply(it.next()));
        }
    }

    /**
     * Computes a new value for each element in the right-open interval
     * {@code [fromIndex, toIndex)} by applying the specified operator to that
     * element. For each element {@code e} in the interval, let
     * {@code newValue = operator.apply(e)}. If {@code newValue} is non-null,
     * the element is replaced with {@code newValue}; if {@code newValue} is
     * {@code null}, the element is removed from this list. Removing an element
     * shifts any subsequent elements to the left, so the next element to be
     * processed is the element that moves into the current position. If
     * {@code fromIndex == toIndex}, this operation has no effect.
     *
     * <p>Returns {@code true} if this operation removed at least one element
     * from this list, i.e. if it caused a structural modification by removal.
     * Replacing an element with a non-null value via {@code set} is not a
     * structural modification.
     *
     * <p>Unless the interval is empty or the operator returns a non-null value
     * for every element in the interval, this operation is a structural
     * modification. Iterators and other traversal objects previously obtained
     * from this list are considered invalid after this operation; their
     * subsequent behavior is unspecified, and they may throw
     * {@link java.util.ConcurrentModificationException}.
     *
     * <p>If the operator itself throws an (unchecked) exception, the exception
     * is rethrown. Elements already processed before the exception may have
     * been replaced or removed; elements not yet processed are left unchanged.
     * The operator should not modify this list during computation.
     *
     * @implSpec
     * An implementation is expected to process the elements originally in the
     * interval in order from {@code fromIndex} to {@code toIndex - 1}, applying
     * the operator to each element and either replacing or removing it
     * according to the result, while adjusting the current position after a
     * removal so that no original element in the interval is skipped. The
     * implementation must return {@code true} if and only if it removed at
     * least one element while processing the interval.
     *
     * @param fromIndex the inclusive lower bound of the range to compute
     * @param toIndex the exclusive upper bound of the range to compute
     * @param operator the function to compute a new value for each element in
     *        the range; returning {@code null} causes the element to be removed
     * @return {@code true} if at least one element was removed from this list by
     *         this operation, i.e. the operation caused a structural
     *         modification by removal; {@code false} if no element was removed,
     *         including when the interval is empty or every element in the
     *         interval was replaced with a non-null value
     * @throws NullPointerException if {@code operator} is {@code null}
     * @throws IndexOutOfBoundsException if {@code fromIndex < 0} or
     *         {@code toIndex > size()}
     * @throws IllegalArgumentException if {@code fromIndex > toIndex}
     * @throws UnsupportedOperationException if the {@code remove} operation is
     *         not supported by this list, or if the {@code set} operation is
     *         not supported and at least one element is to be replaced
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws ClassCastException if the class of a replacement value prevents
     *         it from being stored in this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of a replacement value
     *         prevents it from being stored in this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    default boolean compute(int fromIndex, int toIndex, @NotNull Function<? super E, ? extends E> operator) {
        boolean result = false;
        ListIterator<E> it = this.listIterator(fromIndex);
        while (it.hasNext() && it.previousIndex() < (toIndex - 1)) {
            E newValue = operator.apply(it.next());
            if (newValue != null) {
                it.set(newValue);
            } else {
                it.remove();
                result = true;
            }
        }
        return result;
    }

    /**
     * Inserts the elements in the specified range of the specified array into
     * this list at the specified position (optional operation). Shifts the
     * element currently at that position (if any) and any subsequent elements
     * to the right (increases their indices). The new elements appear in this
     * list in the order they appear in the specified range of the array, with
     * the element at {@code elements[srcIndex]} becoming the element at index
     * {@code dstIndex} in this list.
     *
     * <p>This method is equivalent in effect to
     * {@link #addAll(int, java.util.Collection)} with the elements of the
     * specified range of the array as its argument. The behavior of this
     * operation is undefined if the specified array is modified while the
     * operation is in progress.
     *
     * <p>If {@code length} is zero, this method returns {@code false}. If
     * {@code length} is negative, this method inserts no elements and returns
     * {@code false}. In either case, {@code dstIndex} must still be within the
     * range {@code [0, size()]}.
     *
     * <p>If this list does not permit {@code null} elements and the specified
     * range contains a {@code null} element, this method may throw
     * {@link NullPointerException} when that element is inserted.
     *
     * @param dstIndex index at which to insert the first element from the
     *        specified range; must be between {@code 0} (inclusive) and
     *        {@code size()} (inclusive)
     * @param elements the array containing the elements to be inserted into this
     *        list
     * @param srcIndex the index of the first element in {@code elements} to
     *        insert
     * @param length the number of elements to insert; if zero or negative, no
     *        elements are inserted
     * @return {@code true} if this list changed as a result of the call
     * @throws NullPointerException if {@code elements} is {@code null}, or if the
     *         specified range contains a {@code null} element and this list
     *         does not permit {@code null} elements
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IndexOutOfBoundsException if {@code dstIndex} is out of range
     *         ({@code dstIndex < 0 || dstIndex > size()})
     * @throws ArrayIndexOutOfBoundsException if {@code length} is positive and
     *         {@code srcIndex} is negative, or {@code srcIndex + length} is
     *         greater than the length of {@code elements}
     * @throws UnsupportedOperationException if the {@code add} operation is not
     *         supported by this list
     * @throws ClassCastException if the class of an element in the specified
     *         range prevents it from being added to this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalArgumentException if some property of an element in the
     *         specified range prevents it from being added to this list
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     * @throws IllegalStateException if not all the elements can be added at
     *         this time due to insertion restrictions
     *         (<a href="{@docRoot}/java.base/java/util/Collection.html#optional-restrictions">optional</a>)
     */
    <T extends E> boolean addAll(int dstIndex, @NotNull T[] elements, int srcIndex, int length);

    @NotNull
    ListExt<E> subList(int fromIndex, int toIndex);

    /**
     * Returns a Jumbo list iterator over the elements in this list in proper
     * sequence.
     *
     * <p>This method is intended for Jumbo lists, that is, lists whose index
     * range and size may exceed {@link Integer#MAX_VALUE}. The returned
     * iterator exposes long-valued positions through
     * {@link JumboListIterator}.
     *
     * @implSpec The default implementation throws
     *         {@link UnsupportedOperationException}.
     *
     * @return a Jumbo list iterator over the elements in this list
     * @throws UnsupportedOperationException if long-indexed iteration is not
     *         supported by this list
     * @see #listIterator64(long)
     * @see JumboListIterator
     * @see JumboContainer
     */
    @NotNull
    default JumboListIterator<E> listIterator64() {
        throw new UnsupportedOperationException();
    }

    /**
     * Returns a Jumbo list iterator over the elements in this list in proper
     * sequence, starting at the specified position in the list.
     *
     * <p>The specified index indicates the first element that would be
     * returned by an initial call to {@code next}. An initial call to
     * {@code previous} would return the element with the specified index
     * minus one.
     *
     * <p>This method is intended for Jumbo lists, that is, lists whose index
     * range and size may exceed {@link Integer#MAX_VALUE}. The returned
     * iterator exposes long-valued positions through
     * {@link JumboListIterator}.
     *
     * @implSpec The default implementation throws
     *         {@link UnsupportedOperationException}.
     *
     * @param index index of the first element to be returned from the list
     *        iterator (by a call to {@code next})
     * @return a Jumbo list iterator over the elements in this list, starting
     *         at the specified position
     * @throws IndexOutOfBoundsException if {@code index} is less than zero or
     *         greater than the list size
     * @throws UnsupportedOperationException if long-indexed iteration is not
     *         supported by this list
     * @see #listIterator64()
     * @see JumboListIterator
     * @see JumboContainer
     */
    @NotNull
    default JumboListIterator<E> listIterator64(long index) {
        throw new UnsupportedOperationException();
    }
}
