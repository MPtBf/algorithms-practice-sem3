package org.example.solver;

/** Решение задачи о количестве путей по карте пещеры. */
public class CavePathsSolver {

    /**
     * Результат подсчёта путей.
     *
     * @param paths количество путей из левой верхней клетки в правую нижнюю
     */
    public record Result(long paths) {
    }

    static final char FREE_SYMBOL = '.';
    static final char OBSTACLE_SYMBOL = '#';

    /** Разобранный вход задачи. */
    private record ParsedInput(char[][] map) {
    }

    /**
     * В первой строке входа находятся {@code rows cols}, затем идут
     * {@code rows} строк карты. Разрешены только ходы вправо и вниз,
     * старт — верхняя левая клетка, финиш — нижняя правая.
     */
    public Result solve(String input) { // DP по клеткам
        char[][] map = parse(input).map;
        int rows = map.length;
        int cols = map[0].length;
        long[][] paths = new long[rows][cols];
        paths[0][0] = 1;

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                if (map[y][x] == OBSTACLE_SYMBOL) {
                    continue;
                }
                // в клетку можно прийти только сверху или слева
                if (y > 0) {
                    paths[y][x] += paths[y - 1][x];
                }
                if (x > 0) {
                    paths[y][x] += paths[y][x - 1];
                }
            }
        }

        return new Result(paths[rows - 1][cols - 1]);
    }

    private static ParsedInput parse(String input) {
        String[] lines = input.replace("\r\n", "\n").strip().split("\n");
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IllegalArgumentException("input is empty");
        }

        String[] header = lines[0].trim().split("\\s+");
        if (header.length != 2) {
            throw new IllegalArgumentException(
                    "first line should contain 2 numbers (rows cols). Found: " + lines[0]);
        }

        int rows = parseNonNegativeInt(header[0], "rows");
        int cols = parseNonNegativeInt(header[1], "cols");

        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException(
                    "dimensions should be > 0. Found: " + lines[0]);
        }
        if (lines.length - 1 != rows) {
            throw new IllegalArgumentException(
                    "number of map rows != rows: " + (lines.length - 1) + " != " + rows);
        }

        char[][] map = new char[rows][cols];
        for (int y = 0; y < rows; y++) {
            String row = lines[y + 1];
            if (row.length() != cols) {
                throw new IllegalArgumentException(
                        "map row width != cols: " + row.length() + " != " + cols);
            }

            for (int x = 0; x < cols; x++) {
                char c = row.charAt(x);
                if (c != FREE_SYMBOL && c != OBSTACLE_SYMBOL) {
                    throw new IllegalArgumentException("invalid symbol in map: '" + c + "'");
                }
                map[y][x] = c;
            }
        }

        return new ParsedInput(map);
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
