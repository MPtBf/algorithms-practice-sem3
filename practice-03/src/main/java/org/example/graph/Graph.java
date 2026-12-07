package org.example.graph;

public interface Graph {
    int getVertexCount();

    boolean isOriented();

    void forEachOutgoing(int from, EdgeConsumer consumer);
}
