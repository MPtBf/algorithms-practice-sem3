package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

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
     * @param m     количество кабелей
     * @param edges список рёбер {@code {u, v, w}}; каждое ребро хранится один раз
     */
    private record ParsedInput(int n, int m, List<int[]> edges) {
    }

    /**
     * В первой строке входа находятся {@code n m}, затем идут {@code m} рёбер
     * {@code u v w}. Веса рёбер могут совпадать.
     */
    public Result solve(String input) {
        ParsedInput parsed = parse(input);
        int n = parsed.n;
        int m = parsed.m;
        List<int[]> edges = parsed.edges;

        // init queue for edge sort
        PriorityQueue<int[]> edgesQueue = new PriorityQueue<>(Math.max(1, m),
                (e1, e2) -> Integer.compare(e1[2], e2[2]));
        edgesQueue.addAll(edges);
        // init DSU
        DisjointSetUnion dsu = new DisjointSetUnion(n);
        long cost = 0;
        int mstEdges = 0;

        // while have edges in queue or have added V-1 edges 
        while (!edgesQueue.isEmpty() && mstEdges < n - 1) {
            // pick one more
            int[] edge = edgesQueue.poll();
            int from = edge[0];
            int to = edge[1];
            int weight = edge[2];

            // check vertices for same root
            if (!dsu.union(from, to)) {
                continue; // ребро замыкает цикл — пропускаем
            }

            // add edge to MST
            cost += weight;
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

        List<int[]> edges = new ArrayList<>(m);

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
            edges.add(new int[]{u, v, w});
        }

        return new ParsedInput(n, m, edges);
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

/**
 * Система непересекающихся множеств (DSU, disjoint set union).
 *
 * <p>Каждый город изначально находится в своём множестве. {@link #union(int, int)}
 * объединяет множества двух городов, а {@link #find(int)} сообщает представителя
 * (корень) множества. Если у двух вершин одинаковый корень, они уже соединены,
 * поэтому ребро между ними замыкает цикл.</p>
 *
 * <p>Используется две оптимизации: сжатие путей в {@code find} и объединение
 * по размеру в {@code union}. Вместе они дают почти константное время на
 * операцию — O(α(n)), где α — обратная функция Аккермана.</p>
 */
class DisjointSetUnion {

    /** {@code parent[v]} — непосредственный родитель вершины {@code v}. */
    private final int[] parent;

    /** {@code size[root]} — количество вершин в множестве с корнем {@code root}. */
    private final int[] size;

    /** Текущее количество непересекающихся множеств. */
    private int components;

    public DisjointSetUnion(int n) {
        parent = new int[n];
        size = new int[n];
        for (int v = 0; v < n; v++) {
            parent[v] = v; // сначала каждая вершина — корень своего множества
            size[v] = 1;
        }
        components = n;
    }

    /**
     * Возвращает корень множества, которому принадлежит {@code v}.
     *
     * <p>Попутно сжимает путь: все вершины на пути к корню начинают
     * указывать прямо на него. Благодаря этому повторные вызовы работают
     * почти мгновенно.</p>
     */
    public int find(int v) {
        if (parent[v] != v) {
            parent[v] = find(parent[v]); // сжатие пути
        }
        return parent[v];
    }

    /**
     * Объединяет множества вершин {@code a} и {@code b}.
     *
     * @return {@code true}, если множества были разными и объединение произошло;
     *         {@code false}, если вершины уже в одном множестве (ребро образует цикл)
     */
    public boolean union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);

        if (rootA == rootB) {
            return false; // уже в одном множестве — добавлять ребро нельзя
        }

        // меньший по размеру корень подвешиваем к большему
        if (size[rootA] < size[rootB]) {
            int tmp = rootA;
            rootA = rootB;
            rootB = tmp;
        }
        parent[rootB] = rootA;
        size[rootA] += size[rootB];
        components--;
        return true;
    }

    /** Проверяет, лежат ли вершины в одном множестве. */
    public boolean connected(int a, int b) {
        return find(a) == find(b);
    }

    /** Количество оставшихся множеств. Для связного графа после MST должно быть 1. */
    public int components() {
        return components;
    }
}