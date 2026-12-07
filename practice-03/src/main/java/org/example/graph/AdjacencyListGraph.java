package org.example.graph;

import java.util.Objects;

public final class AdjacencyListGraph implements Graph {
    private record AdjacencyListNode(int to, long weight, AdjacencyListNode next) {
    }

    private final AdjacencyListNode[] heads;
    private final boolean oriented;

    public AdjacencyListGraph(int vertexCount, boolean oriented) {
        if (vertexCount < 0) {
            throw new IllegalArgumentException("vertexCount must be non-negative: " + vertexCount);
        }
        this.heads = new AdjacencyListNode[vertexCount];
        this.oriented = oriented;
    }

    @Override
    public int getVertexCount() {
        return heads.length;
    }

    @Override
    public boolean isOriented() {
        return oriented;
    }

    /** Добавляет ребро с весом 1. */
    public void addEdge(int from, int to) {
        addEdge(from, to, 1);
    }

    public void addEdge(int from, int to, long weight) {
        validateVertex(from);
        validateVertex(to);

        heads[from] = new AdjacencyListNode(to, weight, heads[from]);
        if (!oriented && from != to) {
            heads[to] = new AdjacencyListNode(from, weight, heads[to]);
        }
    }

    public boolean containsEdge(int from, int to) {
        validateVertex(from);
        validateVertex(to);

        for (AdjacencyListNode edge = heads[from]; edge != null; edge = edge.next()) {
            if (edge.to() == to) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void forEachOutgoing(int from, EdgeConsumer consumer) {
        validateVertex(from);
        Objects.requireNonNull(consumer, "consumer");

        for (AdjacencyListNode edge = heads[from]; edge != null; edge = edge.next()) {
            consumer.accept(edge.to(), edge.weight());
        }
    }

    private void validateVertex(int vertex) {
        if (vertex < 0 || vertex >= heads.length) {
            throw new IndexOutOfBoundsException(
                    "vertex must be in range 0.." + (heads.length - 1) + ": " + vertex);
        }
    }
}
