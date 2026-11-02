package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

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
     * @param n     количество версий
     * @param m     количество дуг зависимостей
     * @param x     версия, после которой нужно посчитать количество
     * @param graph список смежности: для версии {@code u} хранятся версии,
     *              которые зависят от неё
     */
    private record ParsedInput(int n, int m, int x, List<List<Integer>> graph) {
    }

    /**
     * В первой строке входа находятся {@code n m x}, затем идут {@code m} дуг
     * {@code u v}, означающих, что версия {@code u} должна быть опубликована
     * раньше версии {@code v}.
     * <p>
     * При наличии нескольких версий, готовых к публикации, выбирайте версию
     * с меньшим номером, чтобы порядок был детерминированным.
     */
    public Result solve(String input) {
        ParsedInput parsed = parse(input);
        int n = parsed.n;
        int x = parsed.x;
        List<List<Integer>> graph = parsed.graph;

        // init: verticesDependenciesCounts, verticesDepsQueue
        int[] verticesDependenciesCounts = new int[n];
        // go through every from-to map, add 1 dependency to every "to" vertice
        for (int i = 0; i < n; i++){
            for (int j = 0; j < graph.get(i).size(); j++){
                int to = graph.get(i).get(j);
                verticesDependenciesCounts[to]++;
            }
        }
        PriorityQueue<Integer> verticesDepsQueue = new PriorityQueue<>(n);
        // fill with vertice-depCount map
        for (int i = 0; i < n; i++){
            int deps = verticesDependenciesCounts[i];
            if (deps == 0) {
                verticesDepsQueue.add(i);
            }
        }
        int[] publishOrder = new int[n];
        int xPublishPosition = -1;
        int nextPubOrderIndex = 0;
        // while queue
        while (! verticesDepsQueue.isEmpty()){
            // get vertice data
            int verticeNum = verticesDepsQueue.poll();
            // add to order
            publishOrder[nextPubOrderIndex] = verticeNum;
            nextPubOrderIndex++;
            if (verticeNum == x){
                xPublishPosition = nextPubOrderIndex;
            }
            // decrease deps
            for (int i = 0; i < graph.get(verticeNum).size(); i++){
                int to = graph.get(verticeNum).get(i);
                verticesDependenciesCounts[to]--;
                // update entry in queue foreach
                if (verticesDependenciesCounts[to] == 0) {
                    verticesDepsQueue.add(to);
                }
            }
        }
        if (nextPubOrderIndex != n){
            throw new Error("seems like algo does not work correctly");
        }
        if (xPublishPosition == -1){
            throw new Error("seems like algo does not work correctly");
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

        List<List<Integer>> graph = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }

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

            graph.get(u).add(v);
        }

        return new ParsedInput(n, m, x, graph);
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
