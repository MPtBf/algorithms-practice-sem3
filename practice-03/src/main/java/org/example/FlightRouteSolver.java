package org.example;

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
     * @param graph список смежности: для города {@code u} хранятся пары {@code {v, w}}
     */
    private record ParsedInput(int n, int s, List<List<int[]>> graph) {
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
        List<List<int[]>> graph = parsed.graph;

        // init min heap & distances
        PriorityQueue<long[]> visitQueue = new PriorityQueue<>((a,b) -> Long.compare(a[1], b[1]));
        visitQueue.add(new long[]{s, 0});

        long[] distances = new long[n];
        Arrays.fill(distances, INF);
        distances[s] = 0;

        // while queue
        while (!visitQueue.isEmpty()){
            // pick min dist vertice
            long[] vertice = visitQueue.poll();
            // check that vertice is still relevant not to do extra work
            int verticeNum = (int) vertice[0];
            if (vertice[1] > distances[verticeNum]) {
                continue;
            }
            // find neighs
            List<int[]> neighborsFlights = graph.get(verticeNum);
            for (int[] neighFlight : neighborsFlights) {
                // write min dists
                long newDist = vertice[1] + (long) neighFlight[1];
                if(newDist < distances[neighFlight[0]]){
                    distances[neighFlight[0]] = newDist;
                    visitQueue.add(new long[]{neighFlight[0], newDist});
                }
            }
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

        List<List<int[]>> graph = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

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

            graph.get(u).add(new int[]{v, w});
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
