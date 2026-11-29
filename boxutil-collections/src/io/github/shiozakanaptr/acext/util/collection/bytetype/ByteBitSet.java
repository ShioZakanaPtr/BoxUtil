package io.github.shiozakanaptr.acext.util.collection.bytetype;

import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteBidiIterator;
import io.github.shiozakanaptr.acext.api.collection.bytetype.ByteSpliterator;
import io.github.shiozakanaptr.acext.util.function.bytetype.*;
import sun.misc.Unsafe;

import java.io.IOException;
import java.io.Serializable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.*;

/**
 * A {@link java.util.Set} implementation backed by a bitmap over {@code byte} elements.
 *
 * <p>This set stores membership as bits in a fixed-size bitmap indexed by the
 * {@code byte} value, so membership tests and updates are constant-time bit
 * operations. Its performance is far higher than that of a general-purpose
 * {@code Byte} set, and when holding elements it has the lowest memory overhead
 * among nearly all alternatives, since the entire set is represented by the bitmap
 * itself.
 *
 * <p>This set is a fixed capacity collection, any changes capacity method
 * throwing {@link UnsupportedOperationException} when called.
 *
 * <p>This class is {@link Cloneable} and {@link Serializable}. The iteration
 * order of its views follows the natural ordering of {@code byte} keys and is
 * therefore stable across modifications.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public class ByteBitSet extends AbstractByteSet implements Cloneable, Serializable {
    private static final long serialVersionUID = -7142995032377883752L;
    protected final static long NULL_BIT = 0L;

    protected final static Unsafe UNSAFE;

    protected final static long BIT_MARK_FIELD;

    static {
        try {
            final Class<?> fieldClass = Class.forName("java.lang.reflect.Field", false, Class.class.getClassLoader());
            final MethodHandle get = MethodHandles.lookup().findVirtual(fieldClass, "get", MethodType.methodType(Object.class, Object.class));
            final MethodHandle setAccessible = MethodHandles.lookup().findVirtual(fieldClass, "setAccessible", MethodType.methodType(Void.TYPE, boolean.class));
            final Object f = Unsafe.class.getDeclaredField("theUnsafe");
            setAccessible.invoke(f, true);
            UNSAFE = (Unsafe) get.invoke(f, null);

            BIT_MARK_FIELD = UNSAFE.objectFieldOffset(ByteBitSet.class.getDeclaredField("bitMark"));
        } catch (Throwable e) {
            throw new ExceptionInInitializerError("Unsafe init failed: " + e.getMessage());
        }
    }

    protected transient int size = 0;
    protected final transient long[] bitMark = new long[4];

    public ByteBitSet() {}

    public ByteBitSet(final Collection<? extends Byte> source) {
        this();
        this.addAll(source);
    }

    public ByteBitSet(final byte[] source) {
        this();
        this.addAll(source);
    }

    protected int getLimit() {
        int result = 256;
        for (int i = 3; i > -1;) {
            final int space;
            result -= (space = Long.numberOfLeadingZeros(this.bitMark[i--]));
            if (space != 64) break;
        }
        return result;
    }

    public void resize(int newCapacity) {
        throw new UnsupportedOperationException("Fixed capacity");
    }

    public void reserve(int newMaxSize) {
        throw new UnsupportedOperationException("Fixed capacity");
    }

    public void shrink() {
        throw new UnsupportedOperationException("Fixed capacity");
    }

    protected void computeSize() {
        final long[] bitL = this.bitMark;
        this.size = Long.bitCount(bitL[0]) + Long.bitCount(bitL[1]) + Long.bitCount(bitL[2]) + Long.bitCount(bitL[3]);
    }

    public boolean contains(byte o) {
        final int seq;
        return (this.bitMark[(seq = o & 0xff) >>> 6] & 1L << seq) != NULL_BIT;
    }

    public boolean add(byte e) {
        final long[] bitL;
        final int seq, picker;
        final long pos;
        if (((bitL = this.bitMark)[picker = (seq = e & 0xff) >>> 6] & (pos = 1L << seq)) != NULL_BIT) return false;
        bitL[picker] |= pos;
        this.size++;
        return true;
    }

    public boolean removeElement(byte o) {
        final long[] bitL;
        final int seq, picker;
        final long pos;
        if (((bitL = this.bitMark)[picker = (seq = o & 0xff) >>> 6] & (pos = 1L << seq)) != NULL_BIT) {
            bitL[picker] &= ~pos;
            this.size--;
            return true;
        }
        return false;
    }

    public boolean remapping(byte element, ByteFunction<? extends Byte> remappingFunction) {
        final long[] bitL;
        final int seq, picker;
        final long pos;
        if (((bitL = this.bitMark)[picker = (seq = element & 0xff) >>> 6] & (pos = 1L << seq)) != NULL_BIT) {
            final Byte newEle;
            if ((newEle = remappingFunction.apply(element)) != null && element == newEle) return false;
            bitL[picker] &= ~pos;
            if (newEle != null) {
                bitL[picker] |= pos;
            } else this.size--;
            return true;
        }
        return false;
    }

    public void swap(Set<Byte> source) {
        if (this == source || (this.isEmpty() && source.isEmpty())) return;
        if (source instanceof ByteBitSet) {
            final ByteBitSet src = (ByteBitSet) source;
            final int currSize = this.size, srcSize = src.size;
            final long[] currBitL = this.bitMark, srcBitL = src.bitMark.clone();

            src.size = currSize;
            src.bitMark[0] = currBitL[0];
            src.bitMark[1] = currBitL[1];
            src.bitMark[2] = currBitL[2];
            src.bitMark[3] = currBitL[3];
            this.size = srcSize;
            this.bitMark[0] = srcBitL[0];
            this.bitMark[1] = srcBitL[1];
            this.bitMark[2] = srcBitL[2];
            this.bitMark[3] = srcBitL[3];
            return;
        }
        if (this.isEmpty()) {
            this.addAll(source);
            source.clear();
        } else {
            final long[] bitL = Arrays.copyOf(this.bitMark, 4);

            this.clear();
            this.addAll(source);
            source.clear();
            for (int seq = 0; seq < 256; seq++) {
                if ((bitL[seq >>> 6] & ( 1L << seq)) != NULL_BIT) source.add((byte) seq);
            }
        }
    }

    public void forEach(ByteConsumer action) {
        if (this.isEmpty()) return;

        for (int seq = 0; seq < 256; seq++) {
            if ((this.bitMark[seq >>> 6] & ( 1L << seq)) != NULL_BIT) action.accept((byte) seq);
        }
    }

    public boolean addAll(Collection<? extends Byte> c) {
        if (c == this || c.isEmpty()) return false;
        boolean result = false;
        if (c instanceof ByteBitSet) {
            final ByteBitSet cast = (ByteBitSet) c;
            final int oldSize = this.size;
            final long[] currBitL = this.bitMark, srcBitL = cast.bitMark;

            currBitL[0] |= srcBitL[0];
            currBitL[1] |= srcBitL[1];
            currBitL[2] |= srcBitL[2];
            currBitL[3] |= srcBitL[3];

            this.computeSize();
            result = oldSize != this.size;
        } else {
            for (Byte e : c) {
                result |= this.add(e);
            }
        }
        return result;
    }

    public boolean removeIf(BytePredicate filter) {
        if (this.isEmpty()) return false;

        boolean result = false;
        final long[] bitL = this.bitMark;
        for (int seq = 0; seq < 256; seq++) {
            final int picker;
            final long pos;
            if ((bitL[picker = seq >>> 6] & (pos = 1L << seq)) != NULL_BIT && filter.test((byte) seq)) {
                bitL[picker] &= ~pos;
                result = true;
            }
        }
        this.size = Long.bitCount(bitL[0]) + Long.bitCount(bitL[1]) + Long.bitCount(bitL[2]) + Long.bitCount(bitL[3]);
        return result;
    }

    public boolean removeAll(Collection<?> c) {
        if (this.isEmpty()) return false;
        if (c == this) {
            final int oldSize = this.size;
            final long[] bitL = this.bitMark;
            bitL[0] = bitL[1] = bitL[2] = bitL[3] = NULL_BIT;
            this.size = 0;
            return oldSize != this.size;
        }

        if (c instanceof ByteBitSet) {
            final ByteBitSet cast = (ByteBitSet) c;
            final int oldSize = this.size;
            final long[] currBitL = this.bitMark, srcBitL = cast.bitMark;

            currBitL[0] &= ~srcBitL[0];
            currBitL[1] &= ~srcBitL[1];
            currBitL[2] &= ~srcBitL[2];
            currBitL[3] &= ~srcBitL[3];

            this.computeSize();
            return oldSize != this.size;
        } else if (c instanceof List<?>) {
            boolean result = false;
            for (final Object e : c) {
                result |= this.remove(e);
            }
            return result;
        } else {
            if (this.size > c.size()) {
                boolean result = false;
                for (final Object e : c) {
                    result |= this.remove(e);
                }
                return result;
            } else {
                return this.removeIf(c::contains);
            }
        }
    }

    public boolean containsAll(Collection<?> c) {
        if (c == this) return true;
        if (this.isEmpty()) return c.isEmpty();

        if (c instanceof ByteBitSet) {
            final ByteBitSet cast = (ByteBitSet) c;
            final long[] currBitL = this.bitMark, srcBitL = cast.bitMark;

            return (currBitL[0] & srcBitL[0]) == srcBitL[0] &&
                    (currBitL[1] & srcBitL[1]) == srcBitL[1] &&
                    (currBitL[2] & srcBitL[2]) == srcBitL[2] &&
                    (currBitL[3] & srcBitL[3]) == srcBitL[3];
        } else {
            if (c instanceof Set<?> && this.size < c.size()) return false;

            for (final Object e : c) {
                if (!this.contains(e)) return false;
            }
            return true;
        }
    }

    public boolean retainAll(Collection<?> c) {
        if (c == this || this.isEmpty()) return false;

        if (c instanceof ByteBitSet) {
            final ByteBitSet cast = (ByteBitSet) c;
            final int oldSize = this.size;
            final long[] currBitL = this.bitMark, srcBitL = cast.bitMark;

            currBitL[0] &= srcBitL[0];
            currBitL[1] &= srcBitL[1];
            currBitL[2] &= srcBitL[2];
            currBitL[3] &= srcBitL[3];

            this.computeSize();
            return oldSize != this.size;
        } else {
            return this.removeIf((byte l_ele) -> !c.contains(l_ele));
        }
    }

    public int capacity() {
        return 256;
    }

    public int remaining() {
        return 256 - this.size;
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size < 1;
    }

    public ByteBidiIterator iterator() {
        return new SetIterator(false);
    }

    public ByteBidiIterator iteratorReversed() {
        return new SetIterator(true);
    }

    public ByteSpliterator spliterator() {
        return new SetSpliterator(0, -1, 0);
    }

    public long[] table() {
        return this.bitMark;
    }

    public void clear() {
        if (this.isEmpty()) return;
        final long[] bitL = this.bitMark;
        bitL[0] = bitL[1] = bitL[2] = bitL[3] = NULL_BIT;
        this.size = 0;
    }

    public void clear(int newCapacity) {
        if (newCapacity < 0) throw new IllegalArgumentException();
        super.clear();
    }

    protected byte[] prepareArray(final byte[] a) {
        final int sizeL = this.size;
        if (a.length < sizeL) return new byte[sizeL];
        if (a.length > sizeL) a[sizeL] = 0;
        return a;
    }

    protected byte[] slotToArray(final byte[] a) {
        if (this.isEmpty()) return a;

        int idx = 0;
        for (int seq = 0; seq < 256; seq++) {
            final int picker = seq >>> 6;
            final long pos = 1L << seq;
            if ((this.bitMark[picker] & pos) != NULL_BIT) a[idx++] = (byte) seq;
        }
        return a;
    }

    public byte[] toArrayRaw() {
        return this.slotToArray(new byte[this.size]);
    }

    public byte[] toArray(byte[] a) {
        return this.slotToArray(this.prepareArray(a));
    }

    public int hashCode() {
        final long[] bitL = this.bitMark;
        int result = 31 + Long.hashCode(bitL[0]);
        result = 31 * result + Long.hashCode(bitL[1]);
        result = 31 * result + Long.hashCode(bitL[2]);
        return 31 * result + Long.hashCode(bitL[3]);
    }

    public boolean equals(Object o) {
        if (o == this) return true;

        if (o instanceof Set<?>) {
            final Set<?> castSet = (Set<?>) o;
            if (castSet.size() != this.size()) return false;
            try {
                if (castSet instanceof ByteBitSet) {
                    final ByteBitSet cast = (ByteBitSet) castSet;
                    final long[] currBitL = this.bitMark, srcBitL = cast.bitMark;
                    return currBitL[0] == srcBitL[0] &&
                            currBitL[1] == srcBitL[1] &&
                            currBitL[2] == srcBitL[2] &&
                            currBitL[3] == srcBitL[3];
                } else {
                    for (final Object e : castSet) {
                        if (!this.contains(e)) return false;
                    }
                    return true;
                }
            } catch (ClassCastException | NullPointerException unused) {
                return false;
            }
        }
        return false;
    }

    public String toString() {
        if (this.isEmpty()) return "[]";

        final StringBuilder sb = new StringBuilder(this.size * 6 + 2);
        sb.append('[');
        for (int seq = 0; seq < 256; seq++) {
            if ((this.bitMark[seq >>> 6] & (1L << seq)) != NULL_BIT) {
                if (sb.length() > 1) sb.append(',').append(' ');
                sb.append((byte) seq);
            }
        }
        sb.append(']');
        return sb.toString();
    }

    public Object clone() {
        ByteBitSet result;
        try {
            result = (ByteBitSet) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        UNSAFE.putObject(result, BIT_MARK_FIELD, this.bitMark.clone());
        return result;
    }

    private void writeObject(java.io.ObjectOutputStream out) throws IOException {
        final long[] bitL = this.bitMark;
        out.writeLong(bitL[0]);
        out.writeLong(bitL[1]);
        out.writeLong(bitL[2]);
        out.writeLong(bitL[3]);
    }

    private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
        UNSAFE.putObject(this, BIT_MARK_FIELD, new long[]{in.readLong(), in.readLong(), in.readLong(), in.readLong()});
        this.computeSize();
    }

    protected class SetIterator implements ByteBidiIterator {
        protected int preSeq = -1;
        protected int seq;
        protected int limit;

        protected SetIterator(boolean reversed) {
            final int limit;
            this.limit = limit = ByteBitSet.this.getLimit();
            if (reversed) {
                this.seq = limit;
            } else {
                int seqL = 0;
                while (seqL < limit && (ByteBitSet.this.bitMark[seqL >>> 6] & (1L << seqL)) == NULL_BIT) {
                    seqL++;
                }
                this.seq = seqL;
            }
        }

        public boolean hasNext() {
            return this.seq != this.limit;
        }

        public byte nextByte() {
            final int limitL;
            if (this.seq >= (limitL = this.limit)) throw new NoSuchElementException();

            final int result;
            int seqL = result = this.seq;
            while (seqL < limitL && (ByteBitSet.this.bitMark[seqL >>> 6] & (1L << seqL)) == NULL_BIT) {
                seqL++;
            }
            this.seq = seqL;
            return (byte) (this.preSeq = result);
        }

        public boolean hasPrevious() {
            return this.seq != 0;
        }

        public byte previousByte() {
            if (this.seq < 1) throw new NoSuchElementException();

            final int result;
            int seqL = result = this.seq;
            while (seqL > -1 && (ByteBitSet.this.bitMark[seqL >>> 6] & (1L << seqL)) == NULL_BIT) {
                seqL--;
            }
            this.seq = seqL;
            return (byte) (this.preSeq = result);
        }

        public void remove() {
            final long[] bitL = ByteBitSet.this.bitMark;
            final int picker, seqL;
            final long pos;
            if ((seqL = this.preSeq) < 0 || (bitL[picker = seqL >>> 6] & (pos = 1L << seqL)) == NULL_BIT) throw new IllegalStateException();
            bitL[picker] &= ~pos;
            this.preSeq = -1;
            ByteBitSet.this.size--;
            this.limit = ByteBitSet.this.getLimit();
        }

        public void forEachRemaining(ByteConsumer action) {
            final int limitL = this.limit;
            int findPre = this.preSeq;
            for (int seqL = this.seq; seqL < limitL; seqL++) {
                if ((ByteBitSet.this.bitMark[seqL >>> 6] & (1L << seqL)) != NULL_BIT) action.accept((byte) (findPre = seqL));
            }
            this.preSeq = findPre;
            this.seq = limitL;
        }

        public void forEachPrevious(ByteConsumer action) {
            int findPre = this.preSeq;
            for (int seqL = this.seq - 1; seqL > -1; seqL--) {
                if ((ByteBitSet.this.bitMark[seqL >>> 6] & (1L << seqL)) != NULL_BIT) action.accept((byte) (findPre = seqL));
            }
            this.preSeq = findPre;
            this.seq = 0;
        }
    }

    protected class SetSpliterator implements ByteSpliterator {
        protected int seq;
        protected int limitCap;
        protected int estSize;

        protected SetSpliterator(int seq, int limitCap, int estSize) {
            this.seq = seq;
            this.limitCap = limitCap;
            this.estSize = estSize;
        }

        protected int getLimitCap() {
            int newLimit;
            if ((newLimit = this.limitCap) < 0) {
                this.estSize = ByteBitSet.this.size;
                newLimit = this.limitCap = 256;
            }
            return newLimit;
        }

        public ByteSpliterator trySplit() {
            final int newLimit = this.getLimitCap(), newSeq = this.seq, midSeq = (newSeq + newLimit) >>> 1;
            return newSeq < midSeq ? new SetSpliterator(newSeq, this.seq = midSeq, this.estSize >>>= 1) : null;
        }

        public boolean tryAdvance(ByteConsumer action) {
            final int currLimit = this.getLimitCap();

            int seqL;
            for (seqL = this.seq; seqL < currLimit; seqL++) {
                if ((ByteBitSet.this.bitMark[seqL >>> 6] & (1L << seqL)) != NULL_BIT) {
                    action.accept((byte) (this.seq = seqL + 1));
                    return true;
                }
            }
            this.seq = seqL;
            return false;
        }

        public void forEachRemaining(ByteConsumer action) {
            final int currLimit = this.getLimitCap();

            int seqL;
            for (seqL = this.seq; seqL < currLimit; seqL++) {
                if ((ByteBitSet.this.bitMark[seqL >>> 6] & (1L << seqL)) != NULL_BIT) {
                    action.accept((byte) (this.seq = seqL));
                }
            }
            this.seq = seqL;
        }

        public long estimateSize() {
            this.getLimitCap();
            return this.estSize;
        }

        public int characteristics() {
            return (this.limitCap < 0 || this.estSize == ByteBitSet.this.size ? Spliterator.SIZED : 0) | Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL;
        }
    }
}
