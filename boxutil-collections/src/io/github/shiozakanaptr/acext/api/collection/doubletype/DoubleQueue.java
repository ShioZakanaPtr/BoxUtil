package io.github.shiozakanaptr.acext.api.collection.doubletype;

import io.github.shiozakanaptr.acext.api.collection.QueueExt;
import java.util.function.DoubleConsumer;
import io.github.shiozakanaptr.acext.util.function.doubletype.DoubleSupplier;
import org.jetbrains.annotations.NotNull;

import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * Type specialization interface.
 *
 * @see QueueExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface DoubleQueue extends QueueExt<Double>, DoubleCollection, DoubleSupplier {
    default double getRaw() {
        return this.pollRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw()
     */
    @Deprecated
    default Double get() {
        return this.pollRaw();
    }

    double peekRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #peekRaw()
     */
    @Deprecated
    default Double peek() {
        return this.peekRaw();
    }

    default double elementRaw() {
        double result;
        if ((result = this.peekRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #elementRaw()
     */
    @Deprecated
    default Double element() {
        return this.elementRaw();
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(double)
     */
    @Deprecated
    default boolean add(Double element) {
        return DoubleCollection.super.add(element);
    }

    default boolean offer(double element) {
        return this.add(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #offer(double)
     */
    @Deprecated
    default boolean offer(Double element) {
        return this.offer(element.doubleValue());
    }

    double pollRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #pollRaw()
     */
    @Deprecated
    default Double poll() {
        return this.pollRaw();
    }

    default double removeRaw() {
        double result;
        if ((result = this.pollRaw()) == this.getNullElementRaw()) throw new NoSuchElementException();
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeRaw()
     */
    @Deprecated
    default Double remove() {
        return this.removeRaw();
    }

    boolean tryPollExecuteOffer(@NotNull DoubleConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #tryPollExecuteOffer(DoubleConsumer)
     */
    @Deprecated
    default boolean tryPollExecuteOffer(@NotNull Consumer<? super Double> action) {
        return this.tryPollExecuteOffer((double l_t) -> action.accept(l_t));
    }

    default double getNullElementRaw() {
        return (double) 0;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getNullElementRaw()
     */
    @Deprecated
    default Double getNullElement() {
        return this.getNullElementRaw();
    }
}
