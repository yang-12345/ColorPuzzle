package me.yang.colorpuzzle.util.math;

import java.util.*;

/**
 * An implementation of {@code Graph}, which allows loops but has only
 * undirected and unique edges, meaning that there is at most one edge incident
 * to the same vertices. It is used for standard Color Puzzle.
 *
 * @author yang_12345 a.k.a. RikkaKawaii0612
 * @see ColoredVertex
 * @see Edge
 */
public class ClassicGraph<V, E extends UndirectedEdge<V>> implements UndirectedGraph<V, E> {
    private final Set<V> vertices;
    private final Set<E> edges;

    public ClassicGraph() {
        vertices = new HashSet<>();
        edges = new HashSet<>();
    }

    @Override
    public int size() {
        return vertices.size();
    }

    @Override
    public void addVertex(V v) {
        vertices.add(v);
    }

    @Override
    public void removeVertex(V v) {
        vertices.remove(v);
    }

    @Override
    public boolean containsVertex(V v) {
        return vertices.contains(v);
    }

    @Override
    public void addEdge(E e) {
        addVertex(e.u());
        addVertex(e.v());
        edges.add(e);
    }

    @Override
    public void removeEdge(E e) {
        edges.remove(e);
    }

    @Override
    public boolean containsEdge(E e) {
        return edges.contains(e);
    }

    public void removeEdge(V u, V v) {
        Iterator<E> iterator = edgeIterator();
        while (iterator.hasNext())
            if (iterator.next().isOf(u, v)) {
                iterator.remove();
                break;
            }
    }

    @Override
    public void clear() {
        edges.clear();
        vertices.clear();
    }

    @Override
    public boolean areAdjacent(V u, V v) {
        return containsEdge(u, v);
    }

    @Override
    public Iterator<V> vertexIterator() {
        return vertices.iterator();
    }

    @Override
    public Iterator<E> edgeIterator() {
        return edges.iterator();
    }

    public boolean containsEdge(V u, V v) {
        for (E e : edges)
            if (e.isOf(u, v))
                return true;
        return false;
    }

    public Set<V> getVertices() {
        return new HashSet<>(vertices);
    }

    public Set<E> getEdges() {
        return new HashSet<>(edges);
    }
}
