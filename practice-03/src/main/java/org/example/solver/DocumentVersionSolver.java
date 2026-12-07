package org.example.solver;

import org.example.graph.AdjacencyListGraph;
import org.example.graph.Graph;

import java.util.ArrayDeque;
import java.util.Queue;

/** Решение задачи о версиях документа. */
public class DocumentVersionSolver {

    /**
     * Результат обработки версий документа.
     *
     * @param order  порядок публикации версий
     * @param afterX количество версий, опубликованных после версии {@code x}
     */
    public record Result(int[] order, int afterX) {
    }

    /**
     * Разобранный вход задачи.
     *
     * @param x     версия, после которой нужно посчитать количество
     * @param graph ориентированный граф зависимостей
     * @param inDegrees входящие степени версий
     */
    private record ParsedInput(Graph graph, int x, int[] inDegrees) {
    }

    /**
     * В первой строке входа находятся {@code n m x}, затем идут {@code m} дуг
     * {@code u v}, означающих, что версия {@code u} должна быть опубликована
     * раньше версии {@code v}.
     * <p>
     * Готовые версии обрабатываются в порядке добавления в очередь. Изначально
     * они добавляются по возрастанию номера, а соседи каждой версии обходятся
     * в обратном порядке их появления во входных данных.
     * {@code afterX} зависит от полученного порядка публикации.
     */
    public Result solve(String input) {
        // parse input and prepare graph
        ParsedInput parsed = parse(input);
        int n = parsed.graph.getVertexCount();
        int x = parsed.x;
        Graph graph = parsed.graph;
        int[] inDegrees = parsed.inDegrees;

        // add vertices without dependencies to the queue
        Queue<Integer> ready = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (inDegrees[i] == 0) {
                ready.add(i);
            }
        }
        int[] publishOrder = new int[n];
        int xPublishPosition = -1;
        int nextPubOrderIndex = 0;

        // publish ready versions and release their dependents
        while (!ready.isEmpty()) {
            int vertex = ready.remove();
            publishOrder[nextPubOrderIndex] = vertex;
            nextPubOrderIndex++;
            if (vertex == x) {
                xPublishPosition = nextPubOrderIndex;
            }
            graph.forEachOutgoing(vertex, (to, weight) -> {
                inDegrees[to]--;
                if (inDegrees[to] == 0) {
                    ready.add(to);
                }
            });
        }

        // unprocessed versions indicate a cycle
        if (nextPubOrderIndex != n) {
            throw new IllegalArgumentException("dependency graph contains a cycle");
        }

        return new Result(publishOrder, n - xPublishPosition);
    }

    private static ParsedInput parse(String input) {
        String[] lines = input.replace("\r\n", "\n").strip().split("\n");
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IllegalArgumentException("input is empty");
        }

        String[] header = lines[0].trim().split("\\s+");
        if (header.length != 3) {
            throw new IllegalArgumentException(
                    "first line should contain 3 numbers (n m x). Found: " + lines[0]);
        }

        int n = parseNonNegativeInt(header[0], "n");
        int m = parseNonNegativeInt(header[1], "m");
        int x = parseNonNegativeInt(header[2], "x");

        if (n <= 0) {
            throw new IllegalArgumentException("number of versions should be > 0. Found: " + n);
        }
        if (x >= n) {
            throw new IllegalArgumentException(
                    "version x should be in range 0.." + (n - 1) + ". Found: " + x);
        }
        if (lines.length - 1 != m) {
            throw new IllegalArgumentException(
                    "number of edges != m: " + (lines.length - 1) + " != " + m);
        }

        AdjacencyListGraph graph = new AdjacencyListGraph(n, true);
        int[] inDegrees = new int[n];

        for (int i = 0; i < m; i++) {
            String line = lines[i + 1];
            String[] parts = line.trim().split("\\s+");
            if (parts.length != 2) {
                throw new IllegalArgumentException(
                        "edge should contain 2 numbers (u v). Found: " + line);
            }

            int u = parseNonNegativeInt(parts[0], "u");
            int v = parseNonNegativeInt(parts[1], "v");

            if (u >= n || v >= n) {
                throw new IllegalArgumentException(
                        "edge vertex should be in range 0.." + (n - 1) + ". Found: " + line);
            }

            graph.addEdge(u, v);
            inDegrees[v]++;
        }

        return new ParsedInput(graph, x, inDegrees);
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
