package io.github.shiozakanaptr.acext.api.collection.longtype;

import io.github.shiozakanaptr.acext.api.collection.ListExt;
import java.util.function.LongConsumer;
import io.github.shiozakanaptr.acext.util.function.longtype.LongFunction;
import io.github.shiozakanaptr.acext.util.function.longtype.LongUnaryOperator;
import io.github.shiozakanaptr.acext.util.function.inttype.IntToLongFunction;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Type specialization interface.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface LongList extends ListExt<Long>, LongCollection, IntToLongFunction {
    default long applyAs(int index) {
        return this.getRaw(index);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Long apply(int index) {
        return this.getRaw(index);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(int)
     */
    @Deprecated
    default Long apply(Integer index) {
        return this.getRaw(index.intValue());
    }

    long getRaw(int index);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getRaw(int)
     */
    @Deprecated
    default Long get(int index) {
        return this.getRaw(index);
    }

    default long getFirstRaw() {
        if (this.isEmpty()) throw new NoSuchElementException();
        return this.getRaw(0);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getFirstRaw()
     */
    @Deprecated
    default Long getFirst() {
        return this.getFirstRaw();
    }

    default long getLastRaw() {
        if (this.isEmpty()) throw new NoSuchElementException();
        return this.getRaw(this.size() - 1);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getLastRaw()
     */
    @Deprecated
    default Long getLast() {
        return this.getLastRaw();
    }

    long set(int index, long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #set(int, long)
     */
    @Deprecated
    default Long set(int index, Long element) {
        return this.set(index, element.longValue());
    }

    default boolean add(long element) {
        this.add(this.size() - 1, element);
        return true;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(long)
     */
    @Deprecated
    default boolean add(Long element) {
        return this.add(element.longValue());
    }

    void add(int index, long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #add(int, long)
     */
    @Deprecated
    default void add(int index, Long element) {
        this.add(index, element.longValue());
    }

    default void addFirst(long element) {
        this.add(0, element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addFirst(long)
     */
    @Deprecated
    default void addFirst(Long element) {
        this.addFirst(element.longValue());
    }

    default void addLast(long element) {
        this.add(element);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addLast(long)
     */
    @Deprecated
    default void addLast(Long element) {
        this.addLast(element.longValue());
    }

    long removeAtRaw(int index);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeAtRaw(int)
     */
    @Deprecated
    default Long removeAt(int index) {
        return this.removeAtRaw(index);
    }

    boolean removeElement(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeElement(long)
     */
    @Deprecated
    default boolean removeElement(Object element) {
        if (!(element instanceof Long)) return false;
        return this.removeElement(((Long) element).longValue());
    }

    default long removeFirstRaw() {
        if (this.isEmpty()) throw new NoSuchElementException();
        return this.removeAtRaw(0);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeFirstRaw()
     */
    @Deprecated
    default Long removeFirst() {
        return this.removeFirstRaw();
    }

    default long removeLastRaw() {
        return this.removeAtRaw(this.size() - 1);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeLastRaw()
     */
    @Deprecated
    default Long removeLast() {
        return this.removeLastRaw();
    }

    boolean contains(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #contains(long)
     */
    @Deprecated
    default boolean contains(Object element) {
        if (!(element instanceof Long)) return false;
        return this.contains(((Long) element).longValue());
    }

    int indexOf(long element);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #indexOf(long)
     */
    @Deprecated
    default int indexOf(Object element) {
        if (!(element instanceof Long)) return -1;
        return this.indexOf(((Long) element).longValue());
    }

    int lastIndexOf(long o);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #lastIndexOf(long)
     */
    @Deprecated
    default int lastIndexOf(Object element) {
        if (!(element instanceof Long)) return -1;
        return this.lastIndexOf(((Long) element).longValue());
    }

    default long update(int index, @NotNull LongUnaryOperator updateFunction) {
        long newValue = updateFunction.apply(this.getRaw(index));
        this.set(index, newValue);
        return newValue;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(int, LongUnaryOperator)
     */
    @Deprecated
    default Long update(int index, @NotNull Function<? super Long, ? extends Long> updateFunction) {
        return this.update(index, (long l_t) -> updateFunction.apply(l_t).longValue());
    }

    default void swapAt(int fromIndex, int toIndex) {
        long left = this.getRaw(fromIndex);
        long right = this.getRaw(toIndex);
        this.set(fromIndex, right);
        this.set(toIndex, left);
    }

    default void forEach(int fromIndex, int toIndex, LongConsumer action) {
        LongListIterator it = this.listIterator(fromIndex);
        while (it.hasNext() && it.previousIndex() < (toIndex - 1)) {
            action.accept(it.nextLong());
        }
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(int, int, LongConsumer)
     */
    @Deprecated
    default void forEach(int fromIndex, int toIndex, Consumer<? super Long> action) {
        this.forEach(fromIndex, toIndex, (long l_t) -> action.accept(l_t));
    }

    default void replaceAll(@NotNull LongUnaryOperator operator) {
        final LongListIterator li = this.listIterator();
        while (li.hasNext()) {
            li.set(operator.apply(li.nextLong()));
        }
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(LongUnaryOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull UnaryOperator<Long> operator) {
        this.replaceAll((long l_t) -> operator.apply(l_t).longValue());
    }

    default void replace(int fromIndex, int toIndex, LongUnaryOperator operator) {
        LongListIterator it = this.listIterator(fromIndex);
        while (it.hasNext() && it.previousIndex() < (toIndex - 1)) {
            it.set(operator.apply(it.nextLong()));
        }
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(int, int, LongUnaryOperator)
     */
    @Deprecated
    default void replace(int fromIndex, int toIndex, Function<? super Long, ? extends Long> operator) {
        this.replace(fromIndex, toIndex, (long l_t) -> operator.apply(l_t).longValue());
    }

    default boolean compute(int fromIndex, int toIndex, LongFunction<? extends Long> operator) {
        boolean result = false;
        LongListIterator it = this.listIterator(fromIndex);
        while (it.hasNext() && it.previousIndex() < (toIndex - 1)) {
            Long newValue = operator.apply(it.nextLong());
            if (newValue != null) {
                it.set(newValue.longValue());
            } else {
                it.remove();
                result = true;
            }
        }
        return result;
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(int, int, LongFunction)
     */
    @Deprecated
    default boolean compute(int fromIndex, int toIndex, Function<? super Long, ? extends Long> operator) {
        return this.compute(fromIndex, toIndex, (long l_t) -> operator.apply(l_t));
    }

    default boolean addAll(@NotNull long[] elements) {
        return this.addAll(elements, 0, elements.length);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addAll(long[])
     */
    @Deprecated
    default <T extends Long> boolean addAll(@NotNull T[] elements) {
        return LongCollection.super.addAll(elements);
    }

    default boolean addAll(@NotNull long[] elements, int srcIndex, int length) {
        return this.addAll(0, elements, srcIndex, length);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addAll(long[], int, int)
     */
    @Deprecated
    default <T extends Long> boolean addAll(@NotNull T[] elements, int srcIndex, int length) {
        return LongCollection.super.addAll(elements, srcIndex, length);
    }

    boolean addAll(int dstIndex, @NotNull long[] elements, int srcIndex, int length);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #addAll(int, long[], int, int)
     */
    @Deprecated
    default <T extends Long> boolean addAll(int dstIndex, @NotNull T[] elements, int srcIndex, int length) {
        if (length == 0) return false;
        for (int i = 0; i < length; i++) {
            this.add(dstIndex + i, elements[srcIndex + i]);
        }
        return true;
    }

    @NotNull
    LongListIterator listIterator();

    @NotNull
    LongListIterator listIterator(int index);

    default LongJumboListIterator listIterator64() {
        throw new UnsupportedOperationException();
    }

    default LongJumboListIterator listIterator64(long index) {
        throw new UnsupportedOperationException();
    }

    @NotNull
    LongList subList(int fromIndex, int toIndex);

    @NotNull
    LongBidiIterator iterator();

    @NotNull
    LongBidiIterator iteratorReversed();

    @NotNull
    LongSpliterator spliterator();

}
