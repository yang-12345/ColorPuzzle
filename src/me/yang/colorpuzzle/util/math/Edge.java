package me.yang.colorpuzzle.util.math;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;

/**
 * An edge, which contains <b>two non-null</b> objects with a specified type as
 * vertices. An {@code Edge} shows whether the two vertices are connected to
 * each other, or we can say each vertex is adjacent to the edge. The edge may
 * be <i>directed</i> or <i>undirected</i>, and can also have some extra
 * attributes, depending on its implementation.
 * <p>
 * {@code Edge} is an essential part of {@code Graph}, associating vertices and
 * leading them to construct a {@code Graph}.
 * <p>
 * {@code Edge} extends {@code Set} and has a size of 2, which means that it is
 * not empty. Thus, the {@code contains()} method can be useful to check
 * whether a specified object is one of the vertices of an edge through
 * {@code Objects.equals(Object, Object)}. However, it is an
 * <b>unmodifiable</b> set, causing that any operations that may modify the
 * contents of instance, such as {@code add()}, {@code remove()} and
 * {@code clear()}, will lead to a throw of
 * {@code UnsupportedOperationException}.
 *
 * @author yang_12345 a.k.a. RikkaKawaii0612
 *
 * @see Graph
 */
public interface Edge<V> extends Set<V> {
    /**
     * The first vertex.
     *
     * @return the first vertex
     */
    V u();

    /**
     * The second vertex.
     *
     * @return the second vertex
     */
    V v();

    /**
     * Returns whether the edge constructed with {@code u} and {@code v} equals
     * to this edge. If this edge is undirected, the order of the specified
     * objects does not matter; otherwise, they must correspond to the objects
     * adjacent to this edge in order.
     *
     * @param u the first vertex
     * @param v the second vertex
     * @return {@code true} if the edge constructed with {@code u} and
     * {@code v} equals to this edge.
     */
    boolean isOf(V u, V v);

    /**
     * Returns whether the edge is constructed with the specified two vertices.
     * Unlike the {@code isOf(V, V)} method, this method always ignored the
     * order of the specified vertices, like an undirected edge.
     *
     * @param u the first vertex
     * @param v the second vertex
     * @return {@code true} if the edge is constructed with the specified two
     * vertices
     */
    default boolean contains(V u, V v) {
        return Objects.equals(u(), u) && Objects.equals(v(), v)
                || Objects.equals(u(), v) && Objects.equals(v(), u);
    }

    /**
     * An edge always contains <i>two</i> vertices.
     *
     * @return {@code 2}
     */
    @Override
    default int size() {
        return 2;
    }

    /**
     * An edge is always not empty.
     *
     * @return {@code false}
     */
    @Override
    default boolean isEmpty() {
        return false;
    }

    /**
     * Returns whether the given object is one of the vertices in the edge.
     *
     * @param o element whose presence in this set is to be tested
     * @return {@code true} if {@code o} is adjacent to the edge
     */
    @Override
    default boolean contains(Object o) {
        return Objects.equals(u(), o) || Objects.equals(v(), o);
    }

    /**
     * Returns an array containing the two objects adjacent to the edge.
     *
     * @return an array containing elements {@code {u, v}}
     */
    @Override
    default Object[] toArray() {
        return new Object[]{u(), v()};
    }

    /**
     * Returns an array containing the two objects adjacent to the edge. If
     * the length of the specified array >= 2, it is returned therein.
     * Otherwise, a new array is allocated with the runtime type of the
     * specified array and the size of this list.
     *
     * @param a the array into which the elements of this set are to be
     *          stored, if it is big enough; otherwise, a new array of the same
     *          runtime type is allocated for this purpose.
     * @return an array containing elements {@code {u, v}}
     * @throws ArrayStoreException  if the runtime type of the specified array
     *                              is not a supertype of the runtime type of every element in
     *                              this list
     * @throws NullPointerException if the specified array is null
     */
    @Override
    @SuppressWarnings("unchecked")
    default <T> T[] toArray(T[] a) {
        T[] arr = a.length < 2 ? (T[]) Array.newInstance(a.getClass().getComponentType(), 2) : a;
        arr[0] = (T) u();
        arr[1] = (T) v();
        return arr;
    }

    /**
     * Adding operation is not allowed.
     *
     * @throws UnsupportedOperationException invalid operation
     */
    @Override
    default boolean add(V v) {
        throw new UnsupportedOperationException();
    }

    /**
     * Removing operation is not allowed.
     *
     * @throws UnsupportedOperationException invalid operation
     */
    @Override
    default boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    /**
     * Returns whether the specified collection contains all the two objects
     * adjacent to the edge.
     *
     * @param c collection to be checked for containment in this set
     * @return {@code true} whether the specified collection contains all the
     * two objects adjacent to the edge
     */
    @Override
    default boolean containsAll(Collection<?> c) {
        for (Object obj : c)
            if (!contains(obj))
                return false;
        return true;
    }

    /**
     * Adding operation is not allowed.
     *
     * @throws UnsupportedOperationException invalid operation
     */
    @Override
    default boolean addAll(Collection<? extends V> c) {
        throw new UnsupportedOperationException();
    }

    /**
     * Retaining operation is not allowed.
     *
     * @throws UnsupportedOperationException invalid operation
     */
    @Override
    default boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    /**
     * Removing operation is not allowed.
     *
     * @throws UnsupportedOperationException invalid operation
     */
    @Override
    default boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    /**
     * Clearing operation is not allowed.
     *
     * @throws UnsupportedOperationException invalid operation
     */
    @Override
    default void clear() {
        throw new UnsupportedOperationException();
    }
}
