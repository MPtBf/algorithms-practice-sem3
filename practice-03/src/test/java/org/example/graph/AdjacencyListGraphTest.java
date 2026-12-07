package org.example.graph;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdjacencyListGraphTest {
    @Test
    void addsEdgeWithDefaultWeight() {
        AdjacencyListGraph graph = new AdjacencyListGraph(2, true);
        graph.addEdge(0, 1);

        List<String> outgoing = new ArrayList<>();
        graph.forEachOutgoing(0, (to, weight) -> outgoing.add(to + ":" + weight));

        assertEquals(List.of("1:1"), outgoing);
    }

    @Test
    void storesAndVisitsOutgoingEdgesInDirectedGraph() {
        AdjacencyListGraph graph = new AdjacencyListGraph(3, true);
        graph.addEdge(0, 1, 7);

        List<String> outgoing = new ArrayList<>();
        graph.forEachOutgoing(0, (to, weight) -> outgoing.add(to + ":" + weight));

        assertEquals(3, graph.getVertexCount());
        assertTrue(graph.isOriented());
        assertTrue(graph.containsEdge(0, 1));
        assertFalse(graph.containsEdge(1, 0));
        assertEquals(List.of("1:7"), outgoing);
    }

    @Test
    void addsReverseEdgeToUndirectedGraph() {
        AdjacencyListGraph graph = new AdjacencyListGraph(2, false);
        graph.addEdge(0, 1, 4);

        List<String> outgoing = new ArrayList<>();
        graph.forEachOutgoing(1, (to, weight) -> outgoing.add(to + ":" + weight));

        assertFalse(graph.isOriented());
        assertTrue(graph.containsEdge(0, 1));
        assertTrue(graph.containsEdge(1, 0));
        assertEquals(List.of("0:4"), outgoing);
    }

    @Test
    void keepsParallelEdgesAndVisitsUndirectedSelfLoopOnce() {
        AdjacencyListGraph graph = new AdjacencyListGraph(2, false);
        graph.addEdge(0, 1, 4);
        graph.addEdge(0, 1, 9);
        graph.addEdge(1, 1, 6);

        List<String> outgoing = new ArrayList<>();
        graph.forEachOutgoing(1, (to, weight) -> outgoing.add(to + ":" + weight));

        assertEquals(3, outgoing.size());
        assertTrue(outgoing.containsAll(List.of("0:4", "0:9", "1:6")));
    }

    @Test
    void rejectsInvalidVertexIndexesAndNullConsumer() {
        AdjacencyListGraph graph = new AdjacencyListGraph(2, true);

        assertThrows(IllegalArgumentException.class, () -> new AdjacencyListGraph(-1, true));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.addEdge(-1, 0, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.containsEdge(0, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> graph.forEachOutgoing(2, (to, weight) -> {}));
        assertThrows(NullPointerException.class, () -> graph.forEachOutgoing(0, null));
    }
}
