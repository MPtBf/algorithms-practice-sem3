package org.example.graph;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GridGraphTest {
    @Test
    void computesPassableNeighborsOnDemand() {
        GridGraph graph = new GridGraph(new char[][]{
                {'.', '.', '.'},
                {'.', '#', '.'},
                {'.', '.', '.'}
        }, '#');

        List<String> outgoing = new ArrayList<>();
        graph.forEachOutgoing(1, (to, weight) -> outgoing.add(to + ":" + weight));

        assertEquals(9, graph.getVertexCount());
        assertFalse(graph.isOriented());
        assertEquals(List.of("2:1", "0:1"), outgoing);
    }

    @Test
    void wallHasNoOutgoingEdgesAndInputMapIsCopied() {
        char[][] map = {{'.', '#'}};
        GridGraph graph = new GridGraph(map, '#');
        map[0][1] = '.';

        List<Integer> outgoing = new ArrayList<>();
        graph.forEachOutgoing(0, (to, weight) -> outgoing.add(to));

        assertEquals(List.of(), outgoing);
    }

    @Test
    void rejectsInvalidVerticesAndRaggedMaps() {
        GridGraph graph = new GridGraph(new char[][]{{'.'}}, '#');

        assertThrows(IndexOutOfBoundsException.class,
                () -> graph.forEachOutgoing(-1, (to, weight) -> {}));
        assertThrows(IllegalArgumentException.class,
                () -> new GridGraph(new char[][]{{'.'}, {'.', '.'}}, '#'));
    }
}
