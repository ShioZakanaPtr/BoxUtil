package io.github.shiozakanaptr.acext.util;

import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;

/**
 * A factory for obtaining {@link HashBehavior} strategy instances used by
 * hash-based collections to control their hashing and equality behavior.
 *
 * <p>This factory provides a set of built-in strategies exposed through the
 * {@link Strategy} enum. Built-in strategies are singletons and are shared
 * across callers.
 *
 * <p>This class is non-thread-safe.
 *
 * @see HashBehavior
 * @see Strategy
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
public final class HashBehaviorFactory {
    private final static HashBehavior<Object> DEF_DIRECTLY = new DefaultDirectly();
    private final static HashBehavior<Object> DEF_FIBONACCI = new DefaultFibonacci();
    private final static HashBehavior<Object> DEF_BIT_MIX = new DefaultBitMix();
    private final static HashBehavior<Object> DEF_FIBONACCI_MIX = new DefaultFibonacciMix();
    private final static HashBehavior<Object> DEF_MURMURHASH3_FMIX = new DefaultMurmurHash3();

    /**
     * The built-in hashing strategies supported by this factory.
     *
     * @see #get(Strategy)
     */
    public enum Strategy {
        /**
         * A strategy that uses the hash code directly.
         * @see HashingUtil#directly(Object)
         */
        DIRECTLY,
        /**
         * A strategy based on Fibonacci hashing.
         * @see HashingUtil#fibonacci(Object)
         */
        FIBONACCI,
        /**
         * A strategy that uses the hash code directly.
         * @see HashingUtil#bitMix(Object)
         */
        BIT_MIX,
        /**
         * A strategy that uses the hash code directly.
         * @see HashingUtil#fibonacciMix(Object)
         */
        FIBONACCI_MIX,
        /**
         * A strategy that uses the hash code directly.
         * @see HashingUtil#murmurHash3FMix(Object)
         */
        MURMURHASH3_FMIX
    }

    /**
     * Returns the shared {@link HashBehavior} instance for the specified built-in
     * strategy.
     *
     * @param <K> the type of keys handled by the hash behavior
     * @param strategy the built-in strategy whose behavior is to be returned
     * @return the shared hash behavior for the specified strategy
     * @throws NullPointerException if {@code strategy} is {@code null}
     */
    public static <K> HashBehavior<K> get(@NotNull Strategy strategy) {
        switch (strategy) {
            case DIRECTLY: return (HashBehavior<K>) DEF_DIRECTLY;
            case FIBONACCI: return (HashBehavior<K>) DEF_FIBONACCI;
            case BIT_MIX: return (HashBehavior<K>) DEF_BIT_MIX;
            case FIBONACCI_MIX: return (HashBehavior<K>) DEF_FIBONACCI_MIX;
            case MURMURHASH3_FMIX: return (HashBehavior<K>) DEF_MURMURHASH3_FMIX;
            default: throw new IllegalArgumentException();
        }
    }

    /**
     * Returns the shared {@link HashBehavior} instance for the
     * {@link Strategy#DIRECTLY} strategy.
     *
     * @param <K> the type of keys handled by the hash behavior
     * @return the shared directly-hashing behavior
     * @see Strategy#DIRECTLY
     */
    public static <K> HashBehavior<K> directly() {
        return (HashBehavior<K>) DEF_DIRECTLY;
    }

    /**
     * Returns the shared {@link HashBehavior} instance for the
     * {@link Strategy#FIBONACCI} strategy.
     *
     * @param <K> the type of keys handled by the hash behavior
     * @return the shared Fibonacci-hashing behavior
     * @see Strategy#FIBONACCI
     */
    public static <K> HashBehavior<K> fibonacci() {
        return (HashBehavior<K>) DEF_FIBONACCI;
    }

    /**
     * Returns the shared {@link HashBehavior} instance for the
     * {@link Strategy#BIT_MIX} strategy.
     *
     * @param <K> the type of keys handled by the hash behavior
     * @return the shared bit-mixing behavior
     * @see Strategy#BIT_MIX
     */
    public static <K> HashBehavior<K> bitMix() {
        return (HashBehavior<K>) DEF_BIT_MIX;
    }

    /**
     * Returns the shared {@link HashBehavior} instance for the
     * {@link Strategy#FIBONACCI_MIX} strategy.
     *
     * @param <K> the type of keys handled by the hash behavior
     * @return the shared Fibonacci-mixing behavior
     * @see Strategy#FIBONACCI_MIX
     */
    public static <K> HashBehavior<K> fibonacciMix() {
        return (HashBehavior<K>) DEF_FIBONACCI_MIX;
    }

    /**
     * Returns the shared {@link HashBehavior} instance for the
     * {@link Strategy#MURMURHASH3_FMIX} strategy.
     *
     * @param <K> the type of keys handled by the hash behavior
     * @return the shared MurmurHash3 finalizer behavior
     * @see Strategy#MURMURHASH3_FMIX
     */
    public static <K> HashBehavior<K> murmurHash3FMix() {
        return (HashBehavior<K>) DEF_MURMURHASH3_FMIX;
    }

    private final static class DefaultDirectly implements HashBehavior<Object>, Serializable {
        private static final long serialVersionUID = -7142995032377883752L;

        public int hashing(byte key) {
            return key;
        }

        public long hashing64(byte key) {
            return key;
        }

        public int hashing(short key) {
            return key;
        }

        public long hashing64(short key) {
            return key;
        }

        public int hashing(char key) {
            return key;
        }

        public long hashing64(char key) {
            return key;
        }

        public int hashing(int key) {
            return key;
        }

        public long hashing64(int key) {
            return key;
        }

        public int hashing(long key) {
            return Long.hashCode(key);
        }

        public long hashing64(long key) {
            return key;
        }

        public int hashing(float key) {
            return Integer.hashCode(Float.floatToRawIntBits(key));
        }

        public long hashing64(float key) {
            return Float.floatToRawIntBits(key);
        }

        public int hashing(double key) {
            return Long.hashCode(Double.doubleToRawLongBits(key));
        }

        public long hashing64(double key) {
            return Double.doubleToRawLongBits(key);
        }

        public int hashing(@Nullable Object key) {
            return HashingUtil.directly(key);
        }

        public long hashing64(@Nullable Object key) {
            return HashingUtil.directly64(key);
        }

        public String toString() {
            return "Default Directly hash behavior";
        }
    }

    private final static class DefaultFibonacci implements HashBehavior<Object>, Serializable {
        private static final long serialVersionUID = -7142995032377883752L;

        public int hashing(byte key) {
            return HashingUtil.fibonacci(key);
        }

        public long hashing64(byte key) {
            return HashingUtil.fibonacci64(key);
        }

        public int hashing(short key) {
            return HashingUtil.fibonacci(key);
        }

        public long hashing64(short key) {
            return HashingUtil.fibonacci64(key);
        }

        public int hashing(char key) {
            return HashingUtil.fibonacci(key);
        }

        public long hashing64(char key) {
            return HashingUtil.fibonacci64(key);
        }

        public int hashing(int key) {
            return HashingUtil.fibonacci(key);
        }

        public long hashing64(int key) {
            return HashingUtil.fibonacci64(key);
        }

        public int hashing(long key) {
            return Long.hashCode(HashingUtil.fibonacci64(key));
        }

        public long hashing64(long key) {
            return HashingUtil.fibonacci64(key);
        }

        public int hashing(float key) {
            return HashingUtil.fibonacci(Float.floatToRawIntBits(key));
        }

        public long hashing64(float key) {
            return HashingUtil.fibonacci64(Float.floatToRawIntBits(key));
        }

        public int hashing(double key) {
            return Long.hashCode(HashingUtil.fibonacci64(Double.doubleToRawLongBits(key)));
        }

        public long hashing64(double key) {
            return HashingUtil.fibonacci64(Double.doubleToRawLongBits(key));
        }

        public int hashing(@Nullable Object key) {
            return HashingUtil.fibonacci(key);
        }

        public long hashing64(@Nullable Object key) {
            return HashingUtil.fibonacci64(key);
        }

        public String toString() {
            return "Default Fibonacci hash behavior";
        }
    }

    private final static class DefaultBitMix implements HashBehavior<Object>, Serializable {
        private static final long serialVersionUID = -7142995032377883752L;

        public int hashing(byte key) {
            return HashingUtil.bitMix(key);
        }

        public long hashing64(byte key) {
            return HashingUtil.bitMix64(key);
        }

        public int hashing(short key) {
            return HashingUtil.bitMix(key);
        }

        public long hashing64(short key) {
            return HashingUtil.bitMix64(key);
        }

        public int hashing(char key) {
            return HashingUtil.bitMix(key);
        }

        public long hashing64(char key) {
            return HashingUtil.bitMix64(key);
        }

        public int hashing(int key) {
            return HashingUtil.bitMix(key);
        }

        public long hashing64(int key) {
            return HashingUtil.bitMix64(key);
        }

        public int hashing(long key) {
            return Long.hashCode(HashingUtil.bitMix64(key));
        }

        public long hashing64(long key) {
            return HashingUtil.bitMix64(key);
        }

        public int hashing(float key) {
            return HashingUtil.bitMix(Float.floatToRawIntBits(key));
        }

        public long hashing64(float key) {
            return HashingUtil.bitMix64(Float.floatToRawIntBits(key));
        }

        public int hashing(double key) {
            return Long.hashCode(HashingUtil.bitMix64(Double.doubleToRawLongBits(key)));
        }

        public long hashing64(double key) {
            return HashingUtil.bitMix64(Double.doubleToRawLongBits(key));
        }

        public int hashing(@Nullable Object key) {
            return HashingUtil.bitMix(key);
        }

        public long hashing64(@Nullable Object key) {
            return HashingUtil.bitMix64(key);
        }

        public String toString() {
            return "Default BitMix hash behavior";
        }
    }

    private final static class DefaultFibonacciMix implements HashBehavior<Object>, Serializable {
        private static final long serialVersionUID = -7142995032377883752L;

        public int hashing(byte key) {
            return HashingUtil.fibonacciMix(key);
        }

        public long hashing64(byte key) {
            return HashingUtil.fibonacciMix64(key);
        }

        public int hashing(short key) {
            return HashingUtil.fibonacciMix(key);
        }

        public long hashing64(short key) {
            return HashingUtil.fibonacciMix64(key);
        }

        public int hashing(char key) {
            return HashingUtil.fibonacciMix(key);
        }

        public long hashing64(char key) {
            return HashingUtil.fibonacciMix64(key);
        }

        public int hashing(int key) {
            return HashingUtil.fibonacciMix(key);
        }

        public long hashing64(int key) {
            return HashingUtil.fibonacciMix64(key);
        }

        public int hashing(long key) {
            return Long.hashCode(HashingUtil.fibonacciMix64(key));
        }

        public long hashing64(long key) {
            return HashingUtil.fibonacciMix64(key);
        }

        public int hashing(float key) {
            return HashingUtil.fibonacciMix(Float.floatToRawIntBits(key));
        }

        public long hashing64(float key) {
            return HashingUtil.fibonacciMix64(Float.floatToRawIntBits(key));
        }

        public int hashing(double key) {
            return Long.hashCode(HashingUtil.fibonacciMix64(Double.doubleToRawLongBits(key)));
        }

        public long hashing64(double key) {
            return HashingUtil.fibonacciMix64(Double.doubleToRawLongBits(key));
        }

        public int hashing(@Nullable Object key) {
            return HashingUtil.fibonacciMix(key);
        }

        public long hashing64(@Nullable Object key) {
            return HashingUtil.fibonacciMix64(key);
        }

        public String toString() {
            return "Default FibonacciMix hash behavior";
        }
    }

    private final static class DefaultMurmurHash3 implements HashBehavior<Object>, Serializable {
        private static final long serialVersionUID = -7142995032377883752L;

        public int hashing(byte key) {
            return HashingUtil.murmur3HashFMix(key);
        }

        public long hashing64(byte key) {
            return HashingUtil.murmur3HashFMix64(key);
        }

        public int hashing(short key) {
            return HashingUtil.murmur3HashFMix(key);
        }

        public long hashing64(short key) {
            return HashingUtil.murmur3HashFMix64(key);
        }

        public int hashing(char key) {
            return HashingUtil.murmur3HashFMix(key);
        }

        public long hashing64(char key) {
            return HashingUtil.murmur3HashFMix64(key);
        }

        public int hashing(int key) {
            return HashingUtil.murmur3HashFMix(key);
        }

        public long hashing64(int key) {
            return HashingUtil.murmur3HashFMix64(key);
        }

        public int hashing(long key) {
            return Long.hashCode(HashingUtil.murmur3HashFMix64(key));
        }

        public long hashing64(long key) {
            return HashingUtil.murmur3HashFMix64(key);
        }

        public int hashing(float key) {
            return HashingUtil.murmur3HashFMix(Float.floatToRawIntBits(key));
        }

        public long hashing64(float key) {
            return HashingUtil.murmur3HashFMix64(Float.floatToRawIntBits(key));
        }

        public int hashing(double key) {
            return Long.hashCode(HashingUtil.murmur3HashFMix64(Double.doubleToRawLongBits(key)));
        }

        public long hashing64(double key) {
            return HashingUtil.murmur3HashFMix64(Double.doubleToRawLongBits(key));
        }

        public int hashing(@Nullable Object key) {
            return HashingUtil.murmurHash3FMix(key);
        }

        public long hashing64(@Nullable Object key) {
            return HashingUtil.murmurHash3FMix64(key);
        }

        public String toString() {
            return "Default MurmurHash3 hash behavior";
        }
    }

    private HashBehaviorFactory() {}
}
