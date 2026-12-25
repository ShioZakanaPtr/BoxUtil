package io.github.shiozakanaptr.acext.util.collection.chartype;

import io.github.shiozakanaptr.acext.api.collection.Pair;
import io.github.shiozakanaptr.acext.api.collection.chartype.CharDoublePair;

import java.io.Serializable;
import java.util.Objects;

/**
 * A simple mutable {@link Pair} container.
 *
 * <p>This class holds a left and a right element, both of which may be
 * modified after construction via the mutating methods inherited from
 * {@link Pair}. It is typically used when two values cannot conveniently be
 * passed around together, such as when a method must return two results or
 * when a collection stores compound entries.
 *
 * <p>In cases where both values are always available and used together,
 * declaring two separate fields is generally preferable to a pair; a pair is
 * intended for situations where bundling the two values is genuinely useful.
 *
 * <p>This class is {@link Cloneable} and {@link Serializable}.
 *
 * @see Pair
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public class CharDoubleMutablePair implements CharDoublePair, Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;

    protected char le;
    protected double ri;

    public CharDoubleMutablePair() {
        this.le = (char) 0;
        this.ri = (double) 0;
    }

    public CharDoubleMutablePair(char left, double right) {
        this.le = left;
        this.ri = right;
    }

    public char leftRaw() {
        return this.le;
    }

    public double rightRaw() {
        return this.ri;
    }

    public char left(char value) {
        final char result = this.le;
        this.le = value;
        return result;
    }

    public double right(double value) {
        final double result = this.ri;
        this.ri = value;
        return result;
    }

    public boolean isMutable() {
        return true;
    }

    public Object clone() {
        CharDoubleMutablePair result;
        try {
            result = (CharDoubleMutablePair) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        return result;
    }

    public int hashCode() {
        return 31 * (31 + Character.hashCode(this.le)) + Double.hashCode(this.ri);
    }

    public boolean equals(Object object) {
        if (object == this) return true;

        if (object instanceof Pair<?, ?>) {
            final Pair<?, ?> cast = (Pair<?, ?>) object;
            return Objects.equals(this.le, cast.left()) && Objects.equals(this.ri, cast.right());
        }
        return false;
    }

    public String toString() {
        return "[" + this.le + ',' + this.ri + ']';
    }
}
