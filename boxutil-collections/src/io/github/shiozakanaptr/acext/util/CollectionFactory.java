package io.github.shiozakanaptr.acext.util;

import io.github.shiozakanaptr.acext.api.collection.Container;
import io.github.shiozakanaptr.acext.api.collection.HashBehavior;
import io.github.shiozakanaptr.acext.api.collection.HashContainer;
import io.github.shiozakanaptr.acext.api.collection.Pair;
import org.jetbrains.annotations.NotNull;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.*;

/**
 * Factory for obtaining builders for collection implementations that use the
 * library's default, general-purpose choices for common scenarios.
 *
 * <p>The {@code of*} methods return configurable builders such as {@link Lists}
 * and {@link Pairs}. A builder captures configuration and creates collection
 * instances when its {@code create()} method is invoked. The factory selects
 * an implementation intended to be suitable for general use; callers that need
 * a specific implementation should use the corresponding {@code of*} method or
 * configure the returned builder.
 *
 * <p>Builders returned by the {@code of*} methods are reusable. Callers are
 * encouraged to retain and reuse a builder when creating multiple collections
 * with the same configuration, rather than obtaining a new builder for each
 * collection.
 *
 * <p>Callers must distinguish primitive types from their corresponding wrapper
 * types when supplying {@code Class} arguments. A primitive class literal
 * (for example, {@code int.class}) enables creation of the corresponding
 * primitive-specialized implementation when one is available, whereas the
 * wrapper class literal (for example, {@code Integer.class}) selects the
 * reference-type implementation. Only primitive class literals cause a
 * primitive-specialized implementation to be created.
 *
 * <p><strong>Primitive boolean is not supported by {@code ofList},
 * {@code ofSet}, {@code ofQueue}, and {@code ofDeque}.</strong>
 *
 * @since 1.0.0
 * @author ShioZakanaPtr
 */
@SuppressWarnings({"unchecked", "unused"})
public class CollectionFactory {
    static StringBuilder pickPackage() {
        return new StringBuilder("io.github.shiozakanaptr.acext.util.collection.");
    }


    static StringBuilder pickConcurrentPackage() {
        return new StringBuilder("io.github.shiozakanaptr.acext.util.concurrent.");
    }

    static void pickHead(Class<?> clazz, StringBuilder sb) {
        if (clazz == boolean.class) {
            sb.append("booltype.Bool");
        } else if (clazz == byte.class) {
            sb.append("bytetype.Byte");
        } else if (clazz == short.class) {
            sb.append("shorttype.Short");
        } else if (clazz == char.class) {
            sb.append("chartype.Char");
        } else if (clazz == int.class) {
            sb.append("inttype.Int");
        } else if (clazz == long.class) {
            sb.append("longtype.Long");
        } else if (clazz == float.class) {
            sb.append("floattype.Float");
        } else if (clazz == double.class) {
            sb.append("doubletype.Double");
        } else {
            sb.append("objecttype.Obj");
        }
    }

    static void pickNext(Class<?> clazz, StringBuilder sb) {
        if (clazz == boolean.class) {
            sb.append("Bool");
        } else if (clazz == byte.class) {
            sb.append("Byte");
        } else if (clazz == short.class) {
            sb.append("Short");
        } else if (clazz == char.class) {
            sb.append("Char");
        } else if (clazz == int.class) {
            sb.append("Int");
        } else if (clazz == long.class) {
            sb.append("Long");
        } else if (clazz == float.class) {
            sb.append("Float");
        } else if (clazz == double.class) {
            sb.append("Double");
        } else {
            sb.append("Obj");
        }
    }

    static boolean isPrimitiveBool(Class<?> clazz) {
        return clazz == boolean.class;
    }

    static boolean isPrimitive(Class<?> clazz) {
        return clazz == boolean.class ||
                clazz == byte.class ||
                clazz == short.class ||
                clazz == char.class ||
                clazz == int.class ||
                clazz == long.class ||
                clazz == float.class ||
                clazz == double.class;
    }

    static RuntimeException typeNotFound(Class<?> clazz) {
        return new IllegalArgumentException("Not have any implementations that " + clazz.getName() + " as the specific primitive type");
    }

    static RuntimeException factoryFailed(Throwable thr) {
        return new RuntimeException("Failed to find the collection constructor cause ", thr);
    }

    public final static class Lists<E> {
        private int initialCapacity = Container.DEFAULT_INITIAL_CAPACITY;
        private final Supplier<E> supplier;

        private interface Supplier<E> {
            List<E> get(int initialCapacity);
        }

        private Lists(Class<E> elementClass, Supplier<E> supplier) {
            this.supplier = supplier;
        }

        public Lists<E> initialCapacity(int initialCapacity) {
            this.initialCapacity = initialCapacity;
            return this;
        }

        public <C extends List<E>> C create() {
            if (this.supplier != null) {
                return (C) this.supplier.get(this.initialCapacity);
            } else throw new IllegalStateException();
        }
    }

    /**
     * Returns a reusable builder for a general-purpose list using the factory's
     * default implementation for common scenarios.
     *
     * <p>The returned builder can be configured before creating one or more list
     * instances. Reuse the builder when the same configuration is needed
     * multiple times.
     *
     * <p>The {@code elementClass} argument distinguishes primitive types from
     * wrapper types. Supplying a primitive class literal may create a
     * primitive-specialized implementation; supplying the wrapper class literal
     * selects the reference-type implementation. Only primitive class literals
     * trigger creation of primitive-specialized implementations.
     *
     * <p><strong>Primitive boolean is not supported.</strong> Use
     * {@code Boolean.class} instead; passing {@code boolean.class} throws
     * {@link IllegalArgumentException}.
     *
     * @param <E> the element type
     * @param elementClass the element class; primitive and wrapper class
     *        literals have different semantics
     * @return a reusable builder for a general-purpose list
     * @throws IllegalArgumentException if {@code boolean.class} is supplied or
     *         if the specified class is not supported by the selected
     *         implementation
     * @throws RuntimeException if the default implementation cannot be loaded
     *         or instantiated
     * @see Lists
     */
    public static <E> Lists<E> ofList(Class<E> elementClass) {
        if (CollectionFactory.isPrimitiveBool(elementClass)) throw CollectionFactory.typeNotFound(elementClass);

        StringBuilder sb = CollectionFactory.pickPackage();
        CollectionFactory.pickHead(elementClass, sb);
        sb.append("ArrayList");

        try {
            final Class<?> clazz = Class.forName(sb.toString(), false, Class.class.getClassLoader());
            final MethodHandle mh = MethodHandles.lookup().findConstructor(clazz, MethodType.methodType(void.class, int.class));
            return new Lists<>(elementClass, initialCapacity -> {
                try {
                    return (List<E>) mh.invoke(initialCapacity);
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Throwable e) {
            throw CollectionFactory.factoryFailed(e);
        }
    }

    public final static class Sets<E> {
        private boolean autoShrink = false;
        private int initialCapacity;
        private float loadFactor = HashContainer.DEFAULT_LOAD_FACTOR;
        private HashBehavior<E> hashBehavior = HashBehaviorFactory.fibonacci();
        private final SupplierBit<E> supplierBit;
        private final SupplierHash<E> supplierHash;

        private interface SupplierBit<E> {
            Set<E> get(int initialCapacity);
        }

        private interface SupplierHash<E> {
            Set<E> get(int initialCapacity, float loadFactor, HashBehavior<E> hashBehavior, boolean autoShrink);
        }

        private Sets(Class<E> elementClass, SupplierBit<E> bit, SupplierHash<E> hash) {
            this.initialCapacity = bit != null ? 4 : HashContainer.DEFAULT_INITIAL_CAPACITY;
            supplierBit = bit;
            supplierHash = hash;
        }

        public Sets<E> autoShrink(boolean autoShrink) {
            this.autoShrink = autoShrink;
            return this;
        }

        public Sets<E> initialCapacity(int initialCapacity) {
            this.initialCapacity = initialCapacity;
            return this;
        }

        public Sets<E> loadFactor(float loadFactor) {
            this.loadFactor = loadFactor;
            return this;
        }

        public Sets<E> hashBehavior(@NotNull HashBehavior<E> hashBehavior) {
            this.hashBehavior = Objects.requireNonNull(hashBehavior);
            return this;
        }

        public <C extends Set<E>> C create() {
            if (this.supplierBit != null) {
                return (C) this.supplierBit.get(this.initialCapacity);
            } else if (this.supplierHash != null) {
                return (C) this.supplierHash.get(this.initialCapacity, this.loadFactor, this.hashBehavior, this.autoShrink);
            } else throw new IllegalStateException();
        }
    }

    /**
     * Returns a reusable builder for a general-purpose set using the factory's
     * default implementation for common scenarios.
     *
     * <p>The returned builder can be configured before creating one or more set
     * instances. Reuse the builder when the same configuration is needed
     * multiple times.
     *
     * <p>The {@code elementClass} argument distinguishes primitive types from
     * wrapper types. Supplying a primitive class literal may create a
     * primitive-specialized implementation; supplying the wrapper class literal
     * selects the reference-type implementation. Only primitive class literals
     * trigger creation of primitive-specialized implementations.
     *
     * <p><strong>Primitive boolean is not supported.</strong> Use
     * {@code Boolean.class} instead; passing {@code boolean.class} throws
     * {@link IllegalArgumentException}.
     *
     * @param <E> the element type
     * @param elementClass the element class; primitive and wrapper class
     *        literals have different semantics
     * @return a reusable builder for a general-purpose set
     * @throws IllegalArgumentException if {@code boolean.class} is supplied or
     *         if the specified class is not supported by the selected
     *         implementation
     * @throws RuntimeException if the default implementation cannot be loaded
     *         or instantiated
     * @see Sets
     */
    public static <E> Sets<E> ofSet(Class<E> elementClass) {
        if (CollectionFactory.isPrimitiveBool(elementClass)) throw CollectionFactory.typeNotFound(elementClass);

        StringBuilder sb = CollectionFactory.pickPackage();
        CollectionFactory.pickHead(elementClass, sb);
        if (elementClass == byte.class) {
            sb.append("BitSet");
        } else {
            sb.append("LinearProbingHashSet");
        }

        try {
            final Class<?> clazz = Class.forName(sb.toString(), false, Class.class.getClassLoader());
            if (elementClass == byte.class) {
                final MethodHandle mh = MethodHandles.lookup().findConstructor(clazz, MethodType.methodType(void.class, int.class));
                return new Sets<>(elementClass, (initialCapacity) -> {
                    try {
                        return (Set<E>) mh.invoke(initialCapacity);
                    } catch (Throwable e) {
                        throw new RuntimeException(e);
                    }
                }, null);
            } else {
                final MethodHandle mh = MethodHandles.lookup().findConstructor(clazz, MethodType.methodType(void.class, int.class, float.class, HashBehavior.class, boolean.class));
                return new Sets<>(elementClass, null, (initialCapacity, loadFactor, hashBehavior, autoShrink) -> {
                    try {
                        return (Set<E>) mh.invoke(initialCapacity, loadFactor, hashBehavior, autoShrink);
                    } catch (Throwable e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        } catch (Throwable e) {
            throw CollectionFactory.factoryFailed(e);
        }
    }

    public final static class Queues<E> {
        private int initialCapacity = Container.DEFAULT_INITIAL_CAPACITY;
        private final Supplier<E> supplier;

        private interface Supplier<E> {
            Queue<E> get(int initialCapacity);
        }

        private Queues(Class<E> elementClass, Supplier<E> supplier) {
            this.supplier = supplier;
        }

        public Queues<E> initialCapacity(int initialCapacity) {
            this.initialCapacity = initialCapacity;
            return this;
        }

        public <C extends Queue<E>> C create() {
            if (this.supplier != null) {
                return (C) this.supplier.get(this.initialCapacity);
            } else throw new IllegalStateException();
        }
    }

    /**
     * Returns a reusable builder for a general-purpose queue using the factory's
     * default implementation for common scenarios.
     *
     * <p>The returned builder can be configured before creating one or more
     * queue instances. Reuse the builder when the same configuration is needed
     * multiple times.
     *
     * <p>The {@code elementClass} argument distinguishes primitive types from
     * wrapper types. Supplying a primitive class literal may create a
     * primitive-specialized implementation; supplying the wrapper class literal
     * selects the reference-type implementation. Only primitive class literals
     * trigger creation of primitive-specialized implementations.
     *
     * <p><strong>Primitive boolean is not supported.</strong> Use
     * {@code Boolean.class} instead; passing {@code boolean.class} throws
     * {@link IllegalArgumentException}.
     *
     * @param <E> the element type
     * @param elementClass the element class; primitive and wrapper class
     *        literals have different semantics
     * @return a reusable builder for a general-purpose queue
     * @throws IllegalArgumentException if {@code boolean.class} is supplied or
     *         if the specified class is not supported by the selected
     *         implementation
     * @throws RuntimeException if the default implementation cannot be loaded
     *         or instantiated
     * @see Queues
     */
    public static <E> Queues<E> ofQueue(Class<E> elementClass) {
        if (CollectionFactory.isPrimitiveBool(elementClass)) throw CollectionFactory.typeNotFound(elementClass);

        StringBuilder sb = CollectionFactory.pickPackage();
        CollectionFactory.pickHead(elementClass, sb);
        sb.append("ArrayDeque");

        try {
            final Class<?> clazz = Class.forName(sb.toString(), false, Class.class.getClassLoader());
            final MethodHandle mh = MethodHandles.lookup().findConstructor(clazz, MethodType.methodType(void.class, int.class));
            return new Queues<>(elementClass, initialCapacity -> {
                try {
                    return (Queue<E>) mh.invoke(initialCapacity);
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Throwable e) {
            throw CollectionFactory.factoryFailed(e);
        }
    }

    public final static class Deques<E> {
        private int initialCapacity = Container.DEFAULT_INITIAL_CAPACITY;
        private final Supplier<E> supplier;

        private interface Supplier<E> {
            Deque<E> get(int initialCapacity);
        }

        private Deques(Class<E> elementClass, Supplier<E> supplier) {
            this.supplier = supplier;
        }

        public Deques<E> initialCapacity(int initialCapacity) {
            this.initialCapacity = initialCapacity;
            return this;
        }

        public <C extends Deque<E>> C create() {
            if (this.supplier != null) {
                return (C) this.supplier.get(this.initialCapacity);
            } else throw new IllegalStateException();
        }
    }

    /**
     * Returns a reusable builder for a general-purpose deque using the factory's
     * default implementation for common scenarios.
     *
     * <p>The returned builder can be configured before creating one or more deque
     * instances. Reuse the builder when the same configuration is needed
     * multiple times.
     *
     * <p>The {@code elementClass} argument distinguishes primitive types from
     * wrapper types. Supplying a primitive class literal may create a
     * primitive-specialized implementation; supplying the wrapper class literal
     * selects the reference-type implementation. Only primitive class literals
     * trigger creation of primitive-specialized implementations.
     *
     * <p><strong>Primitive boolean is not supported.</strong> Use
     * {@code Boolean.class} instead; passing {@code boolean.class} throws
     * {@link IllegalArgumentException}.
     *
     * @param <E> the element type
     * @param elementClass the element class; primitive and wrapper class
     *        literals have different semantics
     * @return a reusable builder for a general-purpose deque
     * @throws IllegalArgumentException if {@code boolean.class} is supplied or
     *         if the specified class is not supported by the selected
     *         implementation
     * @throws RuntimeException if the default implementation cannot be loaded
     *         or instantiated
     * @see Deques
     */
    public static <E> Deques<E> ofDeque(Class<E> elementClass) {
        if (CollectionFactory.isPrimitiveBool(elementClass)) throw CollectionFactory.typeNotFound(elementClass);

        StringBuilder sb = CollectionFactory.pickPackage();
        CollectionFactory.pickHead(elementClass, sb);
        sb.append("ArrayDeque");

        try {
            final Class<?> clazz = Class.forName(sb.toString(), false, Class.class.getClassLoader());
            final MethodHandle mh = MethodHandles.lookup().findConstructor(clazz, MethodType.methodType(void.class, int.class));
            return new Deques<>(elementClass, initialCapacity -> {
                try {
                    return (Deque<E>) mh.invoke(initialCapacity);
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Throwable e) {
            throw CollectionFactory.factoryFailed(e);
        }
    }

    public final static class Pairs<L, R> {
        private final Supplier<L, R> supplier;

        private interface Supplier<L, R> {
            Pair<L, R> get();
        }

        private Pairs(Class<L> leftClass, Class<R> rightClass, Supplier<L, R> supplier) {
            this.supplier = supplier;
        }

        public <C extends Pair<L, R>> C create() {
            if (this.supplier != null) {
                return (C) this.supplier.get();
            } else throw new IllegalStateException();
        }
    }

    /**
     * Returns a reusable builder for a pair collection using the factory's
     * default implementation for common scenarios.
     *
     * <p>The returned builder can be configured before creating one or more pair
     * instances. Reuse the builder when the same configuration is needed
     * multiple times.
     *
     * <p>The {@code leftClass} and {@code rightClass} arguments distinguish
     * primitive types from wrapper types. Supplying a primitive class literal
     * may create a primitive-specialized implementation; supplying the wrapper
     * class literal selects the reference-type implementation. Only primitive
     * class literals trigger creation of primitive-specialized implementations.
     *
     * @param <L> the left element type
     * @param <R> the right element type
     * @param leftClass the left element class; primitive and wrapper class
     *        literals have different semantics
     * @param rightClass the right element class; primitive and wrapper class
     *        literals have different semantics
     * @return a reusable builder for a pair collection
     * @throws IllegalArgumentException if the specified classes are not
     *         supported by the selected implementation
     * @throws RuntimeException if the default implementation cannot be loaded
     *         or instantiated
     * @see Pairs
     */
    public static <L, R> Pairs<L, R> ofPair(Class<L> leftClass, Class<R> rightClass) {
        StringBuilder sb = CollectionFactory.pickPackage();
        CollectionFactory.pickHead(leftClass, sb);
        CollectionFactory.pickNext(rightClass, sb);
        sb.append("MutablePair");

        try {
            final Class<?> clazz = Class.forName(sb.toString(), false, Class.class.getClassLoader());
            final MethodHandle mh = MethodHandles.lookup().findConstructor(clazz, MethodType.methodType(void.class));
            return new Pairs<>(leftClass, rightClass, () -> {
                try {
                    return (Pair<L, R>) mh.invoke();
                } catch (Throwable e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Throwable e) {
            throw CollectionFactory.factoryFailed(e);
        }
    }

    private CollectionFactory() {}
}
