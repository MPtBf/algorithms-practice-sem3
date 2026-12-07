package org.example.solver;

import org.example.graph.DisjointSetUnion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Решение задачи о минимальной стоимости электросети. */
public class PowerGridSolver {

    /**
     * Результат построения минимального остовного дерева.
     *
     * @param cost  суммарная стоимость выбранных кабелей
     * @param edges число рёбер в остове
     */
    public record Result(long cost, int edges) {
    }

    /**
     * Разобранный вход задачи.
     *
     * @param n     количество городов
     * @param edges список рёбер; каждое ребро хранится один раз
     */
    private record ParsedInput(int n, List<Edge> edges) {
    }

    private record Edge(int from, int to, int weight) {
    }

    /**
     * В первой строке входа находятся {@code n m}, затем идут {@code m} рёбер
     * {@code u v w}. Веса рёбер могут совпадать.
     */
    public Result solve(String input) {
        // parse input
        ParsedInput parsed = parse(input);
        int n = parsed.n;
        List<Edge> edges = parsed.edges;

        // sort edges by weight
        edges.sort(Comparator.comparingInt(Edge::weight));

        // initialize DSU and result
        DisjointSetUnion dsu = new DisjointSetUnion(n);
        long cost = 0;
        int mstEdges = 0;

        // actual kruskal: select edges that connect different components
        for (Edge edge : edges) {
            if (mstEdges == n - 1) {
                break;
            }
            if (!dsu.union(edge.from(), edge.to())) {
                continue;
            }
            cost += edge.weight();
            mstEdges++;
        }

        // у связного графа остов содержит ровно n - 1 ребро
        if (mstEdges != n - 1) {
            throw new IllegalArgumentException(
                    "graph is disconnected: MST has " + mstEdges + " edges, expected " + (n - 1));
        }

        return new Result(cost, mstEdges);
    }

    private static ParsedInput parse(String input) {
        String[] lines = input.replace("\r\n", "\n").strip().split("\n");
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IllegalArgumentException("input is empty");
        }

        String[] header = lines[0].trim().split("\\s+");
        if (header.length != 2) {
            throw new IllegalArgumentException(
                    "first line should contain 2 numbers (n m). Found: " + lines[0]);
        }

        int n = parseNonNegativeInt(header[0], "n");
        int m = parseNonNegativeInt(header[1], "m");

        if (n <= 0) {
            throw new IllegalArgumentException("number of cities should be > 0. Found: " + n);
        }
        if (lines.length - 1 != m) {
            throw new IllegalArgumentException(
                    "number of edges != m: " + (lines.length - 1) + " != " + m);
        }

        List<Edge> edges = new ArrayList<>(m);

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

            // кабели неориентированные: для Краскала достаточно хранить ребро один раз
            edges.add(new Edge(u, v, w));
        }

        return new ParsedInput(n, edges);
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
