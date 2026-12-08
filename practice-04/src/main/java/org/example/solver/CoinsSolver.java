package org.example.solver;

import java.util.Arrays;

/** Решение задачи о минимальном числе монет для оплаты обеда. */
public class CoinsSolver {

    /**
     * Результат подбора монет.
     *
     * @param coins минимальное число монет или {@code -1}, если сумма недостижима
     */
    public record Result(int coins) {
    }

    /** Разобранный вход задачи. */
    private record ParsedInput(int sum, int[] nominals) {
    }

    /**
     * В первой строке входа находятся {@code n S}, во второй — {@code n}
     * положительных номиналов. Каждый номинал можно использовать неограниченно.
     */
    public Result solve(String input) { // DP по сумме
        ParsedInput parsed = parse(input);
        int sum = parsed.sum;
        int[] nominals = parsed.nominals;

        int[] minCoins = new int[sum + 1];
        Arrays.fill(minCoins, Integer.MAX_VALUE);
        minCoins[0] = 0;

        for (int currentSum = 1; currentSum <= sum; currentSum++) {
            for (int nominal : nominals) {
                if (nominal > currentSum) {
                    continue;
                }
                int previous = minCoins[currentSum - nominal];
                if (previous != Integer.MAX_VALUE && previous + 1 < minCoins[currentSum]) {
                    minCoins[currentSum] = previous + 1;
                }
            }
        }

        return minCoins[sum] == Integer.MAX_VALUE
                ? new Result(-1)
                : new Result(minCoins[sum]);
    }

    private static ParsedInput parse(String input) {
        String[] lines = input.replace("\r\n", "\n").strip().split("\n");
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IllegalArgumentException("input is empty");
        }

        String[] header = lines[0].trim().split("\\s+");
        if (header.length != 2) {
            throw new IllegalArgumentException(
                    "first line should contain 2 numbers (n S). Found: " + lines[0]);
        }

        int n = parseNonNegativeInt(header[0], "n");
        int sum = parseNonNegativeInt(header[1], "S");

        if (n <= 0) {
            throw new IllegalArgumentException("number of nominals should be > 0. Found: " + n);
        }
        if (lines.length < 2) {
            throw new IllegalArgumentException("second line with nominals is missing");
        }

        String[] parts = lines[1].trim().split("\\s+");
        if (parts.length != n) {
            throw new IllegalArgumentException(
                    "number of nominals != n: " + parts.length + " != " + n);
        }

        int[] nominals = new int[n];
        for (int i = 0; i < n; i++) {
            int nominal = parseNonNegativeInt(parts[i], "nominal");
            if (nominal <= 0) {
                throw new IllegalArgumentException(
                        "nominal should be > 0. Found: " + nominal);
            }
            nominals[i] = nominal;
        }

        return new ParsedInput(sum, nominals);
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
