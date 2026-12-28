package io.github.shiozakanaptr.acext.util;

import io.github.shiozakanaptr.acext.api.collection.Container;
import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import io.github.shiozakanaptr.acext.api.collection.HashContainer;
import io.github.shiozakanaptr.acext.exception.CapacityOverflowException;
import sun.misc.Unsafe;

import java.io.StreamCorruptedException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Objects;

/**
 * An internal utility class providing shared helpers for collection
 * implementation classes in {@code ACEXT}.
 *
 * <p>This class contains low-level support routines used by the concrete
 * collection implementations, including capacity computation, argument and
 * state validation, and standardized exception throwing. These helpers exist to
 * keep the implementation classes consistent and to avoid duplicating such
 * logic across them.
 *
 * <p><strong>This class is not part of the public API.</strong> It is intended
 * solely for use by collection implementation classes within {@code ACEXT}.
 * Ordinary developers should not call, extend, or otherwise depend on the
 * members of this class, as its contents may change or be removed anytime
 * without notice. For this reason, individual methods are not documented.
 * <strong>So DO NOT use them.</strong>
 *
 * <p>All members of this class are static. This class cannot be instantiated.
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public final class InternalCollectionUtil {
    private final static Unsafe UNSAFE;

    static {
        try {
            final Class<?> fieldClass = Class.forName("java.lang.reflect.Field", false, Class.class.getClassLoader());
            final MethodHandle get = MethodHandles.lookup().findVirtual(fieldClass, "get", MethodType.methodType(Object.class, Object.class));
            final MethodHandle setAccessible = MethodHandles.lookup().findVirtual(fieldClass, "setAccessible", MethodType.methodType(Void.TYPE, boolean.class));
            final Object unsafe = Unsafe.class.getDeclaredField("theUnsafe");
            setAccessible.invoke(unsafe, true);
            UNSAFE = (Unsafe) get.invoke(unsafe, null);
        } catch (Throwable e) {
            throw new ExceptionInInitializerError("Unsafe init failed: " + e.getMessage());
        }
    }

    public static Unsafe getUnsafe() {
        return UNSAFE;
    }

    // ====================================
    // ============= common ===============
    // ====================================

    public static void checkCacheLine(short cacheLinePadding) {
        if (cacheLinePadding < 7 || (cacheLinePadding & (cacheLinePadding - 1)) != 0) throw new IllegalArgumentException("Illegal cache line size '" + cacheLinePadding + '\'');
    }

    public static void checkCapacity(long cap, long max) {
        if (!(cap >= 0 && cap <= max)) throw new IllegalArgumentException("Capacity overflow '" + cap + "' over '" + max + '\'');
    }

    public static void checkCapacity(long cap) {
        checkCapacity(cap, Container.MAXIMUM_CAPACITY);
    }

    public static void checkIndex(long index, long min, long max) {
        if (!(index >= min && index <= max)) throw new IndexOutOfBoundsException("Illegal index '" + index + "' out of range [" + min + ',' + max + ']');
    }

    public static void checkBound(long index, long min, long max) {
        if (!(index >= min && index < max)) throw new IndexOutOfBoundsException("Illegal index '" + index + "' out of range [" + min + ',' + max + ')');
    }

    public static void checkRange(long fromIndex, long toIndex, long fromLimit, long toLimit) {
        if (fromIndex < fromLimit) throw new IndexOutOfBoundsException("Out of bounds '" + fromIndex + '\'');
        if (toIndex > toLimit) throw new IndexOutOfBoundsException("Out of bounds '" + toIndex + '\'');
        if (fromIndex > toIndex) throw new IllegalArgumentException("Inverted index range [" + fromIndex + ',' + toIndex + ')');
    }

    public static int expandArray(int length) {
        int reqCap = length < 64 ? length << 1 : length + (length >>> 1) + 1;
        if (length < Container.MAXIMUM_CAPACITY) reqCap = Math.min(reqCap, Container.MAXIMUM_CAPACITY);
        else throw new CapacityOverflowException();
        return reqCap;
    }

    // ====================================
    // ============== hash ================
    // ====================================

    public static int getCapacityPOT(int rawCap) {
        return 2 << (31 ^ Integer.numberOfLeadingZeros(rawCap - 1));
    }

    public static long getCapacityPOT(long rawCap) {
        return 2L << (63 ^ Long.numberOfLeadingZeros(rawCap - 1L));
    }

    public static int getHashTableCapacity(int elementSize, float loadFactor) {
        return (int) Math.max(checkHashCapacity(getCapacityPOT((long) Math.ceil(elementSize / (double) loadFactor))), 2);
    }

    public static int getHashTableThreshold(int capacity, float loadFactor, boolean reservedNull) {
        final int remaining = (int) Math.floor(capacity * (double) loadFactor);
        if (!(remaining >= 0 && remaining <= HashContainer.MAXIMUM_CAPACITY)) throw new IllegalArgumentException("Remaining overflow '" + capacity + "', load factor '" + loadFactor + "' reservedNull '" + reservedNull + '\'');
        final int result = Math.max(remaining, 1);
        return reservedNull ? result + 1 : result;
    }

    public static int checkHashCapacity(int cap) {
        checkCapacity(cap, HashContainer.MAXIMUM_CAPACITY);
        return cap;
    }

    public static long checkHashCapacity(long cap) {
        checkCapacity(cap, HashContainer.MAXIMUM_CAPACITY);
        return cap;
    }

    public static float checkHashLoadFactor(float loadFactor, float min, float max) {
        if (!(Float.isFinite(loadFactor) && loadFactor >= min && loadFactor <= max)) throw new IllegalArgumentException("Illegal load factor '" + loadFactor + "' out of range [" + min + ',' + max + ']');
        return loadFactor;
    }

    public static int expandHashArray(int length) {
        final int reqCap;
        if (!((reqCap = length << 1) >= 0 && reqCap <= HashContainer.MAXIMUM_CAPACITY)) throw new CapacityOverflowException();
        return reqCap;
    }

    // ====================================
    // ============ hash-half =============
    // ====================================

    public static int getHashTableCapacityHalf(int elementSize, float loadFactor) {
        return (int) Math.max(checkHashCapacityHalf(getCapacityPOT((long) Math.ceil(elementSize / (double) loadFactor))), 2);
    }

    public static int getHashTableThresholdHalf(int capacity, float loadFactor, boolean reservedNull) {
        final int remaining = (int) Math.floor(capacity * (double) loadFactor);
        if (!(remaining >= 0 && remaining <= HashContainer.MAXIMUM_HALF_CAPACITY)) throw new IllegalArgumentException("Remaining overflow '" + capacity + "', load factor '" + loadFactor + "' reservedNull '" + reservedNull + '\'');
        final int result = Math.max(remaining, 1);
        return reservedNull ? result + 1 : result;
    }

    public static int checkHashCapacityHalf(int cap) {
        checkCapacity(cap, HashContainer.MAXIMUM_HALF_CAPACITY);
        return cap;
    }

    public static long checkHashCapacityHalf(long cap) {
        checkCapacity(cap, HashContainer.MAXIMUM_HALF_CAPACITY);
        return cap;
    }

    public static int expandHashArrayHalf(int length) {
        final int reqCap;
        if (!((reqCap = length << 1) >= 0 && reqCap <= HashContainer.MAXIMUM_HALF_CAPACITY)) throw new CapacityOverflowException();
        return reqCap;
    }

    // ====================================
    // ============= serial ===============
    // ====================================

    public final static class SerialCheck {
        public static void ioCheckSize(long size, long min, long max) throws StreamCorruptedException {
            if (!(size >= min && size <= max)) throw new StreamCorruptedException("Illegal collection size expected [" + min + ',' + max + "] but actual '" + size + '\'');
        }

        public static void ioCheckElementCount(long currCount, long expectedCount) throws StreamCorruptedException {
            if (currCount > expectedCount) throw new StreamCorruptedException("Illegal elements count: expected '" + expectedCount + "' but actual '" + currCount + '\'');
        }

        public static void ioCheckElementIsDuplicate(Object target) throws StreamCorruptedException {
            throw new StreamCorruptedException("Duplicate element '" + target + '\'');
        }

        public static void ioCheckKeyIsDuplicate(Object target) throws StreamCorruptedException {
            throw new StreamCorruptedException("Duplicate key '" + target + '\'');
        }

        public static void ioCheckValueIsDuplicate(Object target) throws StreamCorruptedException {
            throw new StreamCorruptedException("Duplicate value '" + target + '\'');
        }

        public static int ioGetHashTableCapacity(long elementSize, float loadFactor, long max) throws StreamCorruptedException {
            final long cap = getCapacityPOT((long) Math.ceil(elementSize / (double) loadFactor));
            if (!(cap >= 0 && cap <= max)) throw new StreamCorruptedException("Illegal capacity from size '" + elementSize + "' and load factor '" + loadFactor + "', over '" + max + '\'');
            return (int) Math.max(cap, 2);
        }

        public static void ioCheckHashBehavior(HashBehavior<?> behavior) throws StreamCorruptedException {
            if (behavior == null) throw new StreamCorruptedException("Illegal hash behavior 'NULL'");
        }

        public static void ioCheckHashLoadFactor(float loadFactor, float min, float max) throws StreamCorruptedException {
            if (!(Float.isFinite(loadFactor) && loadFactor >= min && loadFactor <= max)) throw new StreamCorruptedException("Illegal collection size expected [" + min + ',' + max + "] but actual '" + loadFactor + '\'');
        }

        private SerialCheck() {}
    }

    // ====================================
    // ============= wrapper ==============
    // ====================================

    public static boolean arrayEquals(byte[] src, int srcFrom, int srcTo, byte[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (src[i++] != dst[j++]) return false;
        }
        return true;
    }

    public static boolean arrayEquals(short[] src, int srcFrom, int srcTo, short[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (src[i++] != dst[j++]) return false;
        }
        return true;
    }

    public static boolean arrayEquals(int[] src, int srcFrom, int srcTo, int[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (src[i++] != dst[j++]) return false;
        }
        return true;
    }

    public static boolean arrayEquals(long[] src, int srcFrom, int srcTo, long[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (src[i++] != dst[j++]) return false;
        }
        return true;
    }

    public static boolean arrayEquals(char[] src, int srcFrom, int srcTo, char[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (src[i++] != dst[j++]) return false;
        }
        return true;
    }

    public static boolean arrayEquals(float[] src, int srcFrom, int srcTo, float[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (src[i++] != dst[j++]) return false;
        }
        return true;
    }

    public static boolean arrayEquals(double[] src, int srcFrom, int srcTo, double[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (src[i++] != dst[j++]) return false;
        }
        return true;
    }

    public static boolean arrayEquals(Object[] src, int srcFrom, int srcTo, Object[] dst, int dstFrom, int dstTo) {
        if (src == dst) return true;
        if (src == null || dst == null) return false;
        if (srcTo - srcFrom != dstTo - dstFrom) return false;
        for (int i = srcFrom, j = dstFrom; i < srcTo;) {
            if (!Objects.equals(src[i++], dst[j++])) return false;
        }
        return true;
    }

    // ====================================
    // 有一个认为 反射/io包内容(包括但不限于)是不安全的，所以cl给ban了 的游戏直接调用会thr
    // 以下统一包一层处理
    // ====================================

    public static <T> T[] newEmptyArray(T[] sourceType, int length) {
        return (T[]) java.lang.reflect.Array.newInstance(sourceType.getClass().getComponentType(), length);
    }

    private InternalCollectionUtil() {}
}
