package me.yang.colorpuzzle.util.math;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * An edge, which contains <b>two nullable objects</b> with a specified type as
 * vertices. An {@code Edge} shows whether the two vertices are connected to
 * each other, or we can say each vertex is adjacent to the edge, meaning that
 * it is <b>undirected</b>. Therefore, an {@code Edge} with {@code (u, v)}
 * equals to another one with {@code (v, u)}.
 * <p>
 * The class is an implementation of the {@code Set} interface with a size of
 * 2, which means it is not empty. Thus, the {@code contains()} method can be
 * useful to check whether a specified object is one of the vertices of an
 * edge through {@code Objects.equals(Object, Object)}. However, it is an
 * <b>unmodifiable</b> set, causing that any operations that may modify the
 * contents of instance, such as {@code add()}, {@code remove()} and
 * {@code clear()}, will lead to a throw of
 * {@code UnsupportedOperationException}.
 *
 * @author yang_12345 a.k.a. RikkaKawaii0612
 */
public class UndirectedEdge<V> implements Edge<V> {
    private final V u;
    private final V v;

    /**
     * We prefer constructing an {@code Edge} instance by the static method
     * {@code Edge.of(Vertex u, Vertex v)}, where the reason is given.
     *
     * @deprecated use .of(V, V) instead
     * @see #of(V u, V v)
     */
    @Deprecated
    public UndirectedEdge(V u, V v) {
        this.u = u;
        this.v = v;
    }

    @Override
    public V u() {
        return u;
    }

    @Override
    public V v() {
        return v;
    }

    @Override
    public boolean isOf(V u, V v) {
        return Objects.equals(this.u, u) && Objects.equals(this.v, v)
                || Objects.equals(this.u, v) && Objects.equals(this.v, u);
    }

    /**
     * We prefer using this method to create an {@code Edge} instance so that
     * the vertices will be sorted by hashcode. {@code null} or one with a
     * smaller hashcode will be the first vertex {@code u}, and another one
     * will be the second vertex {@code v}.
     *
     * @return a new {@code Edge} containing the given objects as vertices
     */
    public static <V> UndirectedEdge<V> of(V u, V v) {
        return u == null || v != null && u.hashCode() <= v.hashCode() ?
                new UndirectedEdge<>(u, v) : new UndirectedEdge<>(v, u);
    }

    /**
     * Returns an iterator over the two objects adjacent to the edge.
     *
     * @return an iterator over the two objects adjacent to the edge
     */
    @Override
    public Iterator<V> iterator() {
        return new Itr();
    }

    /**
     * Checks whether the edge equals to the specified object.
     *
     * @param o object to be compared for equality with this set
     * @return {@code true} if {@code o} is an instance of {@code Edge} and the
     * objects there are the same as the ones in this edge, checking through
     * {@code Objects.equals(Object, Object)}
     */
    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Edge<?> e)) return false;
        Object u0 = e.u(), v0 = e.v();
        return Objects.equals(u, u0) && Objects.equals(v, v0)
                || Objects.equals(u, v0) && Objects.equals(v, u0);
    }

    /**
     * Converts the edge to a {@code String} like {@code "{u, v}"}.
     *
     * @return a {@code String} illustrating what the edge contains
     */
    @Override
    public String toString() {
        return "{" + this.u + ", " + this.v + "}";
    }

    /**
     * Returns the hashcode of the edge.
     *
     * @return the hashcode of the edge
     */
    @Override
    public int hashCode() {
        return Objects.hash(u, v);
    }


    /**
     * An iterator used for the {@code iterator()} method.
     *
     * @see UndirectedEdge#iterator()
     */
    private class Itr implements Iterator<V> {
        int cursor = 0;

        Itr() {
        }

        @Override
        public boolean hasNext() {
            return cursor < 2;
        }

        @Override
        public V next() {
            if (cursor >= 2)
                throw new NoSuchElementException();
            cursor++;
            return cursor == 0 ? u : v;
        }
    }
}
