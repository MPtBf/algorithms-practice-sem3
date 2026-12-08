package org.example.solver;

import java.util.ArrayList;
import java.util.List;

/** Решение задачи о рюкзаке 0/1 с восстановлением набора предметов. */
public class KnapsackSolver {

    /**
     * Результат выбора предметов.
     *
     * @param value   максимальная суммарная ценность
     * @param indices индексы выбранных предметов в порядке возрастания
     */
    public record Result(long value, int[] indices) {
    }

    /** Один предмет с весом и ценностью. */
    private record Item(int weight, long value) {
    }

    /** Разобранный вход задачи. */
    private record ParsedInput(int capacity, Item[] items) {
    }

    /**
     * В первой строке входа находятся {@code n W}, далее идут {@code n} строк
     * {@code weight value}. Каждый предмет можно взять не более одного раза.
     */
    public Result solve(String input) { // DP по предметам и вместимости
        ParsedInput parsed = parse(input);
        int capacity = parsed.capacity;
        Item[] items = parsed.items;
        int n = items.length;

        // dp[i][w] — лучшая ценность для первых i предметов и вместимости w
        long[][] dp = new long[n + 1][capacity + 1]; // filled with 0s
        for (int i = 1; i <= n; i++) {
            Item item = items[i - 1];
            for (int w = 0; w <= capacity; w++) {
                dp[i][w] = dp[i - 1][w];
                if (item.weight() <= w) {
                    long withItem = dp[i - 1][w - item.weight()] + item.value();
                    if (withItem > dp[i][w]) {
                        dp[i][w] = withItem;
                    }
                }
            }
        }

        // восстанавливаем набор: предмет входил в решение, если ценность изменилась
        List<Integer> chosen = new ArrayList<>();
        int remaining = capacity;
        for (int i = n; i >= 1; i--) {
            if (dp[i][remaining] != dp[i - 1][remaining]) {
                chosen.add(i - 1);
                remaining -= items[i - 1].weight();
            }
        }

        int[] indices = new int[chosen.size()];
        for (int i = 0; i < chosen.size(); i++) {
            indices[i] = chosen.get(chosen.size() - 1 - i); // revert order
        }

        return new Result(dp[n][capacity], indices);
    }

    private static ParsedInput parse(String input) {
        String[] lines = input.replace("\r\n", "\n").strip().split("\n");
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IllegalArgumentException("input is empty");
        }

        String[] header = lines[0].trim().split("\\s+");
        if (header.length != 2) {
            throw new IllegalArgumentException(
                    "first line should contain 2 numbers (n W). Found: " + lines[0]);
        }

        int n = parseNonNegativeInt(header[0], "n");
        int capacity = parseNonNegativeInt(header[1], "W");

        if (n <= 0) {
            throw new IllegalArgumentException("number of items should be > 0. Found: " + n);
        }
        if (lines.length - 1 != n) {
            throw new IllegalArgumentException(
                    "number of items != n: " + (lines.length - 1) + " != " + n);
        }

        Item[] items = new Item[n];
        for (int i = 0; i < n; i++) {
            String line = lines[i + 1];
            String[] parts = line.trim().split("\\s+");
            if (parts.length != 2) {
                throw new IllegalArgumentException(
                        "item should contain 2 numbers (weight value). Found: " + line);
            }

            int weight = parseNonNegativeInt(parts[0], "weight");
            long value = parseNonNegativeInt(parts[1], "value");

            if (weight <= 0) {
                throw new IllegalArgumentException(
                        "weight should be > 0. Found: " + weight);
            }
            items[i] = new Item(weight, value);
        }

        return new ParsedInput(capacity, items);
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
