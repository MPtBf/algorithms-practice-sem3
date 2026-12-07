package org.example.solver;

import org.example.graph.AdjacencyListGraph;
import org.example.graph.Graph;

import java.util.*;

/** Решение задачи о кратчайших маршрутах между городами. */
public class FlightRouteSolver {

    /** Значение расстояния для города, недостижимого из стартового. */
    public static final long INF = Long.MAX_VALUE / 4; // a bit safer for overflow

    /**
     * Результат поиска кратчайших расстояний от стартового города.
     * Позиция в массиве соответствует номеру города.
     */
    public record Result(long[] distances) {
    }

    /**
     * Разобранный вход задачи.
     *
     * @param n     количество городов
     * @param s     стартовый город
     * @param graph ориентированный граф маршрутов
     */
    private record ParsedInput(int n, int s, Graph graph) {
    }

    /** Очередная кандидатная дистанция до вершины. */
    private record QueueEntry(int vertex, long distance) {
    }

    /**
     * В первой строке входа находятся {@code n m s}, затем идут рёбра
     * ориентированного графа {@code u v w}.
     */
    public Result solve(String input) {
        // parse
        ParsedInput parsed = parse(input);
        int n = parsed.n; // count of vertices
        int s = parsed.s; // start vertice number
        Graph graph = parsed.graph;

        // init min heap & distances
        PriorityQueue<QueueEntry> visitQueue = new PriorityQueue<>(
                Comparator.comparingLong(QueueEntry::distance));
        visitQueue.add(new QueueEntry(s, 0));

        long[] distances = new long[n];
        Arrays.fill(distances, INF);
        distances[s] = 0;

        // while queue
        while (!visitQueue.isEmpty()){
            // pick min dist vertice
            QueueEntry entry = visitQueue.poll();
            // check that vertice is still relevant not to do extra work
            int vertex = entry.vertex;
            if (entry.distance > distances[vertex]) {
                continue;
            }
            graph.forEachOutgoing(vertex, (to, weight) -> {
                long newDist = entry.distance + weight;
                if (newDist < distances[to]) {
                    distances[to] = newDist;
                    visitQueue.add(new QueueEntry(to, newDist));
                }
            });
        }
        return new Result(distances);
    }

    private static ParsedInput parse(String input) {
        String[] lines = input.replace("\r\n", "\n").strip().split("\n");
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IllegalArgumentException("input is empty");
        }

        String[] header = lines[0].trim().split("\\s+");
        if (header.length != 3) {
            throw new IllegalArgumentException(
                    "first line should contain 3 numbers (n m s). Found: " + lines[0]);
        }

        int n = parseNonNegativeInt(header[0], "n");
        int m = parseNonNegativeInt(header[1], "m");
        int s = parseNonNegativeInt(header[2], "s");

        if (n <= 0) {
            throw new IllegalArgumentException("number of cities should be > 0. Found: " + n);
        }
        if (s >= n) {
            throw new IllegalArgumentException("start city should be in range 0.." + (n - 1) + ". Found: " + s);
        }
        if (lines.length - 1 != m) {
            throw new IllegalArgumentException(
                    "number of edges != m: " + (lines.length - 1) + " != " + m);
        }

        AdjacencyListGraph graph = new AdjacencyListGraph(n, true);

        for (int i = 0; i < m; i++) {
            String line = lines[i + 1];
            String[] parts = line.trim().split("\\s+");
            if (parts.length != 3) {
                throw new IllegalArgumentException(
                        "edge should contain 3 numbers (u v w). Found: " + line);
            }

            int u = parseNonNegativeInt(parts[0], "u");
            int v = parseNonNegativeInt(parts[1], "v");
            int w = parseNonNegativeInt(parts[2], "w");

            if (u >= n || v >= n) {
                throw new IllegalArgumentException(
                        "edge vertex should be in range 0.." + (n - 1) + ". Found: " + line);
            }

            graph.addEdge(u, v, w);
        }

        return new ParsedInput(n, s, graph);
    }

    private static int parseNonNegativeInt(String value, String name) {
        int parsed;
        try {
            parsed = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid number for " + name + ": " + value, e);
        }
        if (parsed < 0) {
            throw new IllegalArgumentException(name + " should be >= 0. Found: " + parsed);
        }
        return parsed;
    }
}
