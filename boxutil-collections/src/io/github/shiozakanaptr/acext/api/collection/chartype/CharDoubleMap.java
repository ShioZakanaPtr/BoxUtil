package io.github.shiozakanaptr.acext.api.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.EntrySetExt;
import io.github.shiozakanaptr.acext.api.collection.MapExt;
import io.github.shiozakanaptr.acext.api.collection.doubletype.DoubleCollection;
import io.github.shiozakanaptr.acext.util.function.chartype.*;
import io.github.shiozakanaptr.acext.util.function.doubletype.*;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.BiFunction;

/**
 * Type specialization interface.
 *
 * @see MapExt
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public interface CharDoubleMap extends MapExt<Character, Double>, CharToDoubleFunction {
    default double applyAs(char key) {
        return this.get(key);
    }

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #applyAs(char)
     */
    @Deprecated
    default Double apply(Character key) {
        return this.get(key);
    }

    double get(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #get(char)
     */
    @Deprecated
    default Double get(Object key) {
        if (key == null || !(key instanceof Character)) return null;
        return this.get(((Character) key).charValue());
    }

    double getOrDefault(char key, double defaultValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getOrDefault(char, double)
     */
    @Deprecated
    default Double getOrDefault(Object key, Double defaultValue) {
        if (key == null || !(key instanceof Character)) return defaultValue;
        return this.getOrDefault(((Character) key).charValue(), defaultValue.doubleValue());
    }

    double put(char key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #put(char, double)
     */
    @Deprecated
    default Double put(Character key, Double value) {
        return this.put(key.charValue(), value.doubleValue());
    }

    double putIfAbsent(char key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #putIfAbsent(char, double)
     */
    @Deprecated
    default Double putIfAbsent(Character key, Double value) {
        return this.putIfAbsent(key.charValue(), value.doubleValue());
    }

    double getAndAdd(char key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getAndAdd(char, double)
     */
    @Deprecated
    default Double getAndAdd(Character key, Double value) {
        return this.getAndAdd(key.charValue(), value.doubleValue());
    }

    double remove(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(char)
     */
    @Deprecated
    default Double remove(Object key) {
        if (key == null || !(key instanceof Character)) return null;
        return this.remove(((Character) key).charValue());
    }

    boolean remove(char key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remove(char, double)
     */
    @Deprecated
    default boolean remove(Object key, Object value) {
        if (key == null || !(key instanceof Character)) return false;
        if (value == null || !(value instanceof Double)) return false;
        return this.remove(((Character) key).charValue(), ((Double) value).doubleValue());
    }

    double replace(char key, double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, double)
     */
    @Deprecated
    default Double replace(Character key, Double value) {
        if (key == null) return null;
        return this.replace(key.charValue(), value.doubleValue());
    }

    boolean replace(char key, double oldValue, double newValue);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replace(char, double, double)
     */
    @Deprecated
    default boolean replace(Character key, Double oldValue, Double newValue) {
        if (key == null) return false;
        if (oldValue == null) return false;
        return this.replace(key.charValue(), oldValue.doubleValue(), newValue.doubleValue());
    }

    double computeIfAbsent(char key, @NotNull CharFunction<? extends Double> mappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfAbsent(char, CharFunction)
     */
    @Deprecated
    default Double computeIfAbsent(Character key, @NotNull Function<? super Character, ? extends Double> mappingFunction) {
        return this.computeIfAbsent(key.charValue(), (Character l_t) -> mappingFunction.apply(l_t));
    }

    double computeIfPresent(char key, @NotNull CharDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #computeIfPresent(char, CharDoubleBiFunction)
     */
    @Deprecated
    default Double computeIfPresent(Character key, @NotNull BiFunction<? super Character, ? super Double, ? extends Double> remappingFunction) {
        if (key == null) return null;
        return this.computeIfPresent(key.charValue(), (char l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double compute(char key, @NotNull CharDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #compute(char, CharDoubleBiFunction)
     */
    @Deprecated
    default Double compute(Character key, @NotNull BiFunction<? super Character, ? super Double, ? extends Double> remappingFunction) {
        return this.compute(key.charValue(), (char l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double merge(char key, double value, @NotNull DoubleDoubleBiFunction<? extends Double> remappingFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #merge(char, double, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double merge(Character key, @NotNull Double value, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> remappingFunction) {
        return this.merge(key.charValue(), value.doubleValue(), (double l_t, double l_u) -> remappingFunction.apply(l_t, l_u));
    }

    double update(char key, @NotNull DoubleUnaryOperator updateFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #update(char, DoubleUnaryOperator)
     */
    @Deprecated
    default Double update(Character key, @NotNull Function<? super Double, ? extends Double> updateFunction) {
        return this.update(key.charValue(), (double l_t) -> updateFunction.apply(l_t).doubleValue());
    }

    double remapping(char key, @NotNull CharDoubleBiFunction<? extends Character> remappingFunction, DoubleDoubleBiFunction<? extends Double> mergeFunction);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #remapping(char, CharDoubleBiFunction, DoubleDoubleBiFunction)
     */
    @Deprecated
    default Double remapping(Character key, @NotNull BiFunction<? super Character, ? super Double, ? extends Character> remappingFunction, @NotNull BiFunction<? super Double, ? super Double, ? extends Double> mergeFunction) {
        if (key == null) return null;
        return this.remapping(key.charValue(), (char l_t, double l_u) -> remappingFunction.apply(l_t, l_u), (double l_t, double l_u) -> mergeFunction.apply(l_t, l_u));
    }

    boolean swapAt(char from, char to);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #swapAt(char, char)
     */
    @Deprecated
    default boolean swapAt(Character from, Character to) {
        return this.swapAt(from.charValue(), to.charValue());
    }

    boolean containsKey(char key);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsKey(char)
     */
    @Deprecated
    default boolean containsKey(Object key) {
        if (key == null || !(key instanceof Character)) return false;
        return this.containsKey(((Character) key).charValue());
    }

    boolean containsValue(double value);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #containsValue(double)
     */
    @Deprecated
    default boolean containsValue(Object value) {
        if (value == null || !(value instanceof Double)) return false;
        return this.containsValue(((Double) value).doubleValue());
    }

    void forEach(@NotNull CharDoubleBiConsumer action);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #forEach(CharDoubleBiConsumer)
     */
    @Deprecated
    default void forEach(@NotNull BiConsumer<? super Character, ? super Double> action) {
        this.forEach((char l_t, double l_u) -> action.accept(l_t, l_u));
    }

    void replaceAll(@NotNull CharDoubleBiOperator function);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #replaceAll(CharDoubleBiOperator)
     */
    @Deprecated
    default void replaceAll(@NotNull BiFunction<? super Character, ? super Double, ? extends Double> function) {
        this.replaceAll((char l_t, double l_u) -> function.apply(l_t, l_u).doubleValue());
    }

    boolean removeIf(@NotNull CharDoubleBiPredicate filter);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #removeIf(CharDoubleBiPredicate)
     */
    @Deprecated
    default boolean removeIf(@NotNull BiPredicate<? super Character, ? super Double> filter) {
        return this.removeIf((char l_t, double l_u) -> filter.test(l_t, l_u));
    }

    double getDefaultReturnValueRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #getDefaultReturnValueRaw()
     */
    @Deprecated
    default Double getDefaultReturnValue() {
        return this.getDefaultReturnValueRaw();
    }

    double setDefaultReturnValue(double newDefault);

    /**
     * @deprecated Please use the corresponding method that using primitive type.
     * @see #setDefaultReturnValue(double)
     */
    @Deprecated
    default Double setDefaultReturnValue(Double newDefault) {
        return this.setDefaultReturnValue(newDefault.doubleValue());
    }

    @NotNull
    CharSet keySet();

    @NotNull
    DoubleCollection values();

    @NotNull
    EntrySetExt<CharDoubleMap.Entry> entrySetRaw();

    /**
     * @deprecated Please use the corresponding method that using primitive or actual type.
     * @see #entrySetRaw()
     */
    @Deprecated
    @NotNull
    default EntrySetExt<MapExt.Entry<Character, Double>> entrySet() {
        return (EntrySetExt) this.entrySetRaw();
    }

    interface Entry extends MapExt.Entry<Character, Double> {
        char getKeyRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getKeyRaw()
         */
        @Deprecated
        default Character getKey() {
            return this.getKeyRaw();
        }

        double getValueRaw();

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #getValueRaw()
         */
        @Deprecated
        default Double getValue() {
            return this.getValueRaw();
        }

        double setValue(double newValue);

        /**
         * @deprecated Please use the corresponding method that using primitive type.
         * @see #setValue(double)
         */
        @Deprecated
        default Double setValue(Double value) {
            return this.setValue(value.doubleValue());
        }
    }

}
