package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.DequeExt;
import io.github.shiozakanaptr.acext.util.function.chartype.CharConsumer;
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
public interface CharDeque extends DequeExt<Character>, CharQueue {
    default char peekRaw() {
        return this.peekFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #peekRaw()
     */
    @Deprecated
    default Character peek() {
        return this.peekFirstRaw();
    }

    char peekFirstRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #peekFirstRaw()
     */
    @Deprecated
    default Character peekFirst() {
        return this.peekFirstRaw();
    }

    char peekLastRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #peekLastRaw()
     */
    @Deprecated
    default Character peekLast() {
        return this.peekLastRaw();
    }

    default char elementRaw() {
        return this.getFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #elementRaw()
     */
    @Deprecated
    default Character element() {
        return this.getFirstRaw();
    }

    default char getFirstRaw() {
        char result;
        if ((result = this.peekFirstRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getFirstRaw()
     */
    @Deprecated
    default Character getFirst() {
        return this.getFirstRaw();
    }

    default char getLastRaw() {
        char result;
        if ((result = this.peekLastRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getLastRaw()
     */
    @Deprecated
    default Character getLast() {
        return this.getLastRaw();
    }

    default boolean add(char element) {
        this.addLast(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(char)
     */
    @Deprecated
    default boolean add(Character element) {
        this.addLast(element.charValue());
        return true;
    }

    void addFirst(char element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addFirst(char)
     */
    @Deprecated
    default void addFirst(Character element) {
        this.addFirst(element.charValue());
    }

    void addLast(char element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addLast(char)
     */
    @Deprecated
    default void addLast(Character element) {
        this.addLast(element.charValue());
    }

    default boolean offer(char element) {
        this.addLast(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #offer(char)
     */
    @Deprecated
    default boolean offer(Character element) {
        this.addLast(element.charValue());
        return true;
    }

    default boolean offerFirstRaw(char element) {
        this.addFirst(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #offerFirstRaw(char)
     */
    @Deprecated
    default boolean offerFirst(Character element) {
        this.addFirst(element);
        return true;
    }

    default boolean offerLastRaw(char element) {
        this.addLast(element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #offerLastRaw(char)
     */
    @Deprecated
    default boolean offerLast(Character element) {
        this.addLast(element);
        return true;
    }

    default char pollRaw() {
        return this.pollFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #pollRaw()
     */
    @Deprecated
    default Character poll() {
        return this.pollFirstRaw();
    }

    char pollFirstRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #pollFirstRaw()
     */
    @Deprecated
    default Character pollFirst() {
        return this.pollFirstRaw();
    }

    char pollLastRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #pollLastRaw()
     */
    @Deprecated
    default Character pollLast() {
        return this.pollLastRaw();
    }

    default char removeRaw() {
        return this.removeFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeRaw()
     */
    @Deprecated
    default Character remove() {
        return this.removeFirstRaw();
    }

    default char removeFirstRaw() {
        final char result;
        if ((result = this.pollFirstRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeFirstRaw()
     */
    @Deprecated
    default Character removeFirst() {
        return this.removeFirstRaw();
    }

    default char removeLastRaw() {
        final char result;
        if ((result = this.pollLastRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeLastRaw()
     */
    @Deprecated
    default Character removeLast() {
        return this.removeLastRaw();
    }

    boolean removeFirstOccurrence(char element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeFirstOccurrence(char)
     */
    @Deprecated
    default boolean removeFirstOccurrence(Object element) {
        if (!(element instanceof Character)) return false;
        return this.removeFirstOccurrence(((Character) element).charValue());
    }

    boolean removeLastOccurrence(char element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeLastOccurrence(char)
     */
    @Deprecated
    default boolean removeLastOccurrence(Object element) {
        if (!(element instanceof Character)) return false;
        return this.removeLastOccurrence(((Character) element).charValue());
    }

    default void push(char element) {
        this.addFirst(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #push(char)
     */
    @Deprecated
    default void push(Character element) {
        this.addFirst(element.charValue());
    }

    default char popRaw() {
        return this.removeFirstRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #popRaw()
     */
    @Deprecated
    default Character pop() {
        return this.popRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(char)
     */
    @Deprecated
    default boolean contains(Object element) {
        return CharQueue.super.contains(element);
    }

    boolean tryPollExecuteOfferReversed(@NotNull CharConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #tryPollExecuteOfferReversed(CharConsumer)
     */
    @Deprecated
    default boolean tryPollExecuteOfferReversed(@NotNull Consumer<? super Character> action) {
        return this.tryPollExecuteOfferReversed((char l_t) -> action.accept(l_t));
    }

    @NotNull
    CharBidiIterator iterator();

    @NotNull
    CharBidiIterator iteratorReversed();

    @NotNull CharIterator descendingIterator();
}
