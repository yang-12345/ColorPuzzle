package me.yang.colorpuzzle.util.math;

/**
 * An undirected graph is one without directions, meaning that the edges are
 * only incident to vertices, but do not illustrate where they point.
 * <p>
 * The {@code UndirectedGraph} implements the
 * {@code areAdjacentWithDirection(V, V)} method, redirecting it to
 * {@code areAdjacent(V, V)}.
 *
 * @param <V> type of vertices
 * @param <E> type of edges, which must be undirected
 *
 * @see Graph
 */
public interface UndirectedGraph<V, E extends UndirectedEdge<V>> extends Graph<V, E> {
    /**
     * This method has been redirected to {@code areAdjacent(V, V)}.
     *
     * @param u the first vertex
     * @param v the second vertex
     * @return the same as {@code areAdjacent(V, V)}
     *
     * @see #areAdjacent(V, V)
     */
    @Override
    default boolean areAdjacentWithDirection(V u, V v) {
        return areAdjacent(u, v);
    }
}
