package org.example.graph;

import java.util.Objects;

/** A graph whose vertices are cells in a rectangular grid. */
public final class GridGraph implements Graph {
    private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final char[][] map;
    private final int width;
    private final int vertexCount;
    private final char wallSymbol;

    public GridGraph(char[][] map, char wallSymbol) {
        Objects.requireNonNull(map, "map");
        if (map.length == 0 || map[0] == null || map[0].length == 0) {
            throw new IllegalArgumentException("map must have at least one row and one column");
        }

        this.width = map[0].length;
        this.vertexCount = Math.multiplyExact(map.length, width);
        this.wallSymbol = wallSymbol;
        this.map = new char[map.length][width];

        for (int y = 0; y < map.length; y++) {
            if (map[y] == null || map[y].length != width) {
                throw new IllegalArgumentException("map must be rectangular");
            }
            this.map[y] = map[y].clone();
        }
    }

    @Override
    public int getVertexCount() {
        return vertexCount;
    }

    @Override
    public boolean isOriented() {
        return false;
    }

    @Override
    public void forEachOutgoing(int from, EdgeConsumer consumer) {
        validateVertex(from);
        Objects.requireNonNull(consumer, "consumer");

        int y = from / width;
        int x = from % width;
        if (map[y][x] == wallSymbol) {
            return;
        }

        for (int[] direction : DIRECTIONS) {
            int neighborX = x + direction[0];
            int neighborY = y + direction[1];
            if (neighborX < 0 || neighborX >= width
                    || neighborY < 0 || neighborY >= map.length
                    || map[neighborY][neighborX] == wallSymbol) {
                continue;
            }

            int neighbor = neighborY * width + neighborX;
            consumer.accept(neighbor, 1);
        }
    }

    private void validateVertex(int vertex) {
        if (vertex < 0 || vertex >= vertexCount) {
            throw new IndexOutOfBoundsException(
                    "vertex must be in range 0.." + (vertexCount - 1) + ": " + vertex);
        }
    }
}
