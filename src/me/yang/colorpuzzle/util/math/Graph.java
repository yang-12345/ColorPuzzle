package me.yang.colorpuzzle.util.math;

import java.util.*;
import java.util.stream.Collectors;

/**
 * A mathematical graph, which contains a set of non-null vertices and a set of
 * {@code Edge} which is made up with two of those vertices. Two vertices are
 * <i>adjacent</i> if they are connected by an {@code Edge}. An {@code Edge}
 * that connects two vertices is said to be <i>incident</i> to those.
 * <p>
 * A {@code Graph} may contain only directed or undirected {@code Edge}, allow
 * <i>loops</i>, where vertices are adjacent to themselves, or <i>multiple
 * edges</i>, meaning that there exist more than one {@code Edge} incident to
 * the same vertices, depending on its implementation. However, the vertices
 * must be unique. For standard Color Puzzle, we use {@code ClassicGraph},
 * which only contains undirected and unique {@code Edge} but allows loops.
 * <p>
 * {@code Graph} is modifiable. By the {@code addVertex}, {@code removeVertex},
 * {@code addEdge} and {@code removeEdge} operations, you can write contents
 * into a {@code Graph}. To read a {@code Graph}, you can use
 * {@code containsVertex}, {@code containsEdge}, {@code areAdjacent} and so on.
 * For iteration, the {@code vertexIterator} and {@code edgeIterator} methods
 * are also provided.
 * <p>
 * {@code Graph} is the core of Color Puzzle.
 *
 * @author yang_12345 a.k.a. RikkaKawaii0612
 * @param <V> type of vertices
 * @param <E> type of edges
 *
 * @see Edge
 * @see UndirectedEdge
 * @see UndirectedGraph
 */
public interface Graph<V, E extends Edge<V>> {
    /**
     * Returns count of vertices.
     *
     * @return count of vertices
     */
    int size();

    /**
     * Add the specified vertex to the graph.
     *
     * @param v the vertex that will be added to the graph
     */
    void addVertex(V v);

    /**
     * Removes the specified vertex which has been already in the graph. If it
     * is not in the graph, the method will do nothing.
     *
     * @param v the vertex that will be removed from the graph
     */
    void removeVertex(V v);

    /**
     * Returns whether the specified vertex exists in the graph.
     *
     * @param v the vertex that will be checked
     * @return {@code true} if {@code v} is in the graph
     */
    boolean containsVertex(V v);

    /**
     * Add the specified edge to the graph. If the vertices which the specified
     * edge is incident to do not exist in the graph, they will be added there.
     *
     * @param e the edge that will be added to the graph
     */
    void addEdge(E e);

    /**
     * Removes the specified vertex which has been already in the graph. If it
     * is not in the graph, the method will do nothing.
     *
     * @param e the edge that will be removed from the graph
     */
    void removeEdge(E e);

    /**
     * Returns whether the specified edge exists in the graph.
     *
     * @param e the edge that will be checked
     * @return {@code true} if {@code e} is in the graph
     */
    boolean containsEdge(E e);

    /**
     * Removes all the vertices and edges from the graph.
     */
    void clear();

    /**
     * Returns whether the specified vertices are adjacent. In this method,
     * directions are not considered, which means that swapping the parameters
     * will not change the returned value.
     *
     * @param u the first vertex
     * @param v the second vertex
     * @return {@code true} if {@code u}, {@code v} are adjacent
     */
    boolean areAdjacent(V u, V v);

    /**
     * Returns whether the specified vertices are adjacent with direction,
     * meaning that returned value may change when swap the parameters. In
     * undirected {@code Graph}, it should be the same as
     * {@code areAdjacent(V, V)}.
     *
     * @param u the first vertex
     * @param v the second vertex
     * @return {@code true} if {@code u}, {@code v} are adjacent with direction
     */
    boolean areAdjacentWithDirection(V u, V v);

    /**
     * Returns an iterator of vertices.
     *
     * @return an iterator of vertices
     */
    Iterator<V> vertexIterator();

    /**
     * Returns an iterator of edges.
     *
     * @return an iterator of edges
     */
    Iterator<E> edgeIterator();

    /**
     * Returns a {@code List} of edges incident to the specified vertex.
     * Multiple edges may be contained in the returned {@code List}.
     *
     * @param v the vertex used to check whether an edge is incident to it
     * @return a {@code List} of edges incident to the specified vertex
     */
    default List<E> getIncidentEdges(V v) {
        List<E> list = new ArrayList<>();
        Iterator<E> iterator = edgeIterator();
        E e;
        while (iterator.hasNext())
            if ((e = iterator.next()).contains(v))
                list.add(e);
        return list;
    }

    /**
     * Returns a {@code Set} of vertices adjacent to the specified vertex.
     *
     * @param v the vertex used to check whether a vertex is incident to it
     * @return a {@code Set} of vertices adjacent to the specified vertex
     */
    default Set<V> getAdjacentVertices(V v) {
        return getIncidentEdges(v).stream().map(e -> v.equals(e.u()) ? e.v() : e.u()).collect(Collectors.toSet());
    }
}
