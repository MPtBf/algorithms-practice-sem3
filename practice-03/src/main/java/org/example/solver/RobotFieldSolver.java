package org.example.solver;

import org.example.graph.Graph;
import org.example.graph.GridGraph;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/** Решение задачи о достижимых клетках на поле с роботом. */
public class RobotFieldSolver {

    /** Результат обхода поля. */
    public record Result(int reachable, int maxDistance) {
    }

    static final char ACCESSIBLE_SYMBOL = '.';
    static final char INACCESSIBLE_SYMBOL = '#';
    static final char START_SYMBOL = 'S';

    /**
     * Возвращает количество клеток, достижимых из {@code S}, и максимальное
     * расстояние до достижимой клетки.
     *
     * @param input первая строка содержит {@code h w}, далее идут строки поля
     */
    public Result solve(String input) { // BFS
        ParsedInput parsed = parse(input);
        Graph graph = parsed.graph;
        int startId = parsed.startId;

        Queue<Integer> visitQueue = new ArrayDeque<>();
        int[] distances = new int[graph.getVertexCount()];
        Arrays.fill(distances, -1);
        distances[startId] = 0;
        visitQueue.add(startId);

        int reachablePositionsCount = 0;
        int maxDistance = 0;

        while (!visitQueue.isEmpty()){
            int current = visitQueue.remove();
            int distance = distances[current];
            maxDistance = Math.max(maxDistance, distance);
            graph.forEachOutgoing(current, (neighbor, weight) -> {
                if (distances[neighbor] == -1) {
                    distances[neighbor] = distance + 1;
                    visitQueue.add(neighbor);
                }
            });

            reachablePositionsCount++;
        }

        return new Result(reachablePositionsCount,maxDistance);
    }

    private record ParsedInput(Graph graph, int startId) {
    }

    private static ParsedInput parse(String input) {
        String[] lines = input.lines().toArray(String[]::new);
        if (lines.length == 0) {
            throw new IllegalArgumentException("input is empty");
        }

        String dimensionsLine = lines[0];
        String[] dimensions = dimensionsLine.trim().split("\\s+");
        if (dimensions.length != 2) {
            throw new IllegalArgumentException(
                    "dimensions should be 2 numbers. Found: " + dimensionsLine);
        }

        int h = Integer.parseInt(dimensions[0]);
        int w = Integer.parseInt(dimensions[1]);
        if (h <= 0 || w <= 0) {
            throw new IllegalArgumentException("dimensions should be >0. Found: " + dimensionsLine);
        }
        if (lines.length - 1 != h) {
            throw new IllegalArgumentException(
                    "number of map rows != h: " + (lines.length - 1) + " != " + h);
        }

        char[][] map = new char[h][w];
        int startId = -1;
        for (int y = 0; y < h; y++){
            String row = lines[y + 1];
            if (row.length() != w){ // validate
                throw new IllegalArgumentException("map row width != w: " + row.length() + " != " + w);
            }

            for (int x = 0; x < w; x++){
                char c = row.charAt(x);
                if (c != START_SYMBOL
                        && c != ACCESSIBLE_SYMBOL
                        && c != INACCESSIBLE_SYMBOL) {
                    throw new IllegalArgumentException("invalid symbol in map: '" + c + "'");
                }

                if (c == START_SYMBOL) {
                    if (startId != -1) {
                        throw new IllegalArgumentException("there should be exactly one start point on the map");
                    }
                    startId = y * w + x;
                }
                map[y][x] = c;
            }
        }

        if (startId == -1) {
            throw new IllegalArgumentException("there should be exactly one start point on the map");
        }

        Graph graph = new GridGraph(map, INACCESSIBLE_SYMBOL);
        return new ParsedInput(graph, startId);
    }
}
