package io.github.shiozakanaptr.acext.api.collection.doubletype;

import io.github.shiozakanaptr.acext.api.collection.DequeExt;
import java.util.function.DoubleConsumer;
import org.jetbrains.annotations.NotNull;

import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * Type specialization interface.
 *
 * @see DequeExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface DoubleDeque extends DequeExt<Double>, DoubleQueue {
    default double peekRaw() {
        return this.peekFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #peekRaw()
     */
    @Deprecated
    default Double peek() {
        return this.peekFirstRaw();
    }

    double peekFirstRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #peekFirstRaw()
     */
    @Deprecated
    default Double peekFirst() {
        return this.peekFirstRaw();
    }

    double peekLastRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #peekLastRaw()
     */
    @Deprecated
    default Double peekLast() {
        return this.peekLastRaw();
    }

    default double elementRaw() {
        return this.getFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #elementRaw()
     */
    @Deprecated
    default Double element() {
        return this.getFirstRaw();
    }

    default double getFirstRaw() {
        double result;
        if ((result = this.peekFirstRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getFirstRaw()
     */
    @Deprecated
    default Double getFirst() {
        return this.getFirstRaw();
    }

    default double getLastRaw() {
        double result;
        if ((result = this.peekLastRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getLastRaw()
     */
    @Deprecated
    default Double getLast() {
        return this.getLastRaw();
    }

    default boolean add(double element) {
        this.addLast(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(double)
     */
    @Deprecated
    default boolean add(Double element) {
        this.addLast(element.doubleValue());
        return true;
    }

    void addFirst(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addFirst(double)
     */
    @Deprecated
    default void addFirst(Double element) {
        this.addFirst(element.doubleValue());
    }

    void addLast(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addLast(double)
     */
    @Deprecated
    default void addLast(Double element) {
        this.addLast(element.doubleValue());
    }

    default boolean offer(double element) {
        this.addLast(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #offer(double)
     */
    @Deprecated
    default boolean offer(Double element) {
        this.addLast(element.doubleValue());
        return true;
    }

    default boolean offerFirstRaw(double element) {
        this.addFirst(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #offerFirstRaw(double)
     */
    @Deprecated
    default boolean offerFirst(Double element) {
        this.addFirst(element);
        return true;
    }

    default boolean offerLastRaw(double element) {
        this.addLast(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #offerLastRaw(double)
     */
    @Deprecated
    default boolean offerLast(Double element) {
        this.addLast(element);
        return true;
    }

    default double pollRaw() {
        return this.pollFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #pollRaw()
     */
    @Deprecated
    default Double poll() {
        return this.pollFirstRaw();
    }

    double pollFirstRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #pollFirstRaw()
     */
    @Deprecated
    default Double pollFirst() {
        return this.pollFirstRaw();
    }

    double pollLastRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #pollLastRaw()
     */
    @Deprecated
    default Double pollLast() {
        return this.pollLastRaw();
    }

    default double removeRaw() {
        return this.removeFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeRaw()
     */
    @Deprecated
    default Double remove() {
        return this.removeFirstRaw();
    }

    default double removeFirstRaw() {
        final double result;
        if ((result = this.pollFirstRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeFirstRaw()
     */
    @Deprecated
    default Double removeFirst() {
        return this.removeFirstRaw();
    }

    default double removeLastRaw() {
        final double result;
        if ((result = this.pollLastRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeLastRaw()
     */
    @Deprecated
    default Double removeLast() {
        return this.removeLastRaw();
    }

    boolean removeFirstOccurrence(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeFirstOccurrence(double)
     */
    @Deprecated
    default boolean removeFirstOccurrence(Object element) {
        if (!(element instanceof Double)) return false;
        return this.removeFirstOccurrence(((Double) element).doubleValue());
    }

    boolean removeLastOccurrence(double element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeLastOccurrence(double)
     */
    @Deprecated
    default boolean removeLastOccurrence(Object element) {
        if (!(element instanceof Double)) return false;
        return this.removeLastOccurrence(((Double) element).doubleValue());
    }

    default void push(double element) {
        this.addFirst(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #push(double)
     */
    @Deprecated
    default void push(Double element) {
        this.addFirst(element.doubleValue());
    }

    default double popRaw() {
        return this.removeFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #popRaw()
     */
    @Deprecated
    default Double pop() {
        return this.popRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(double)
     */
    @Deprecated
    default boolean contains(Object element) {
        return DoubleQueue.super.contains(element);
    }

    boolean tryPollExecuteOfferReversed(@NotNull DoubleConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #tryPollExecuteOfferReversed(DoubleConsumer)
     */
    @Deprecated
    default boolean tryPollExecuteOfferReversed(@NotNull Consumer<? super Double> action) {
        return this.tryPollExecuteOfferReversed((double l_t) -> action.accept(l_t));
    }

    @NotNull
    DoubleBidiIterator iterator();

    @NotNull
    DoubleBidiIterator iteratorReversed();

    @NotNull DoubleIterator descendingIterator();
}
