package org.example;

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

    private static final int[][] DIRECTIONS = new int[][]{{1,0},{-1,0},{0,1},{0,-1}};

    /**
     * Возвращает количество клеток, достижимых из {@code S}, и максимальное
     * расстояние до достижимой клетки.
     *
     * @param input первая строка содержит {@code h w}, далее идут строки поля
     */
    public Result solve(String input) { // BFS
        // parse
        input = input.replace("\r\n", "\n");
        int[] dims = validateAndParseDims(input);
        int h = dims[0];
        int w = dims[1];
        char[][] map = validateAndParseMap(input, h, w);

        // init queue, distances
        Queue<int[]> visitQueue = new ArrayDeque<>(w * h);
        int[] startPos = findStartPos(map);
        visitQueue.add(startPos);

        int[][] distances = new int[h][w];
        for (int i = 0; i < h; i++){
            int[] distancesRow = distances[i];
            Arrays.fill(distancesRow, -1);
        }
        distances[startPos[1]][startPos[0]] = 0;

        int reachablePositionsCount = 0;
        int maxDistance = 0;

        // while queue
        while (!visitQueue.isEmpty()){
            int[] pos = visitQueue.poll();
            int distance = distances[pos[1]][pos[0]];

            // add neighbors if is not checked and is not obstacle
            for (int[] dir : DIRECTIONS){
                int neighX = pos[0] + dir[0];
                int neighY = pos[1] + dir[1];
                if (neighX < 0 || neighX >= w
                        || neighY < 0 || neighY >= h){
                    continue;
                }
                if (map[neighY][neighX] == INACCESSIBLE_SYMBOL
                        || distances[neighY][neighX] != -1){
                    continue;
                }
                distances[neighY][neighX] = distance + 1;
                int[] neighPos = new int[]{neighX, neighY};
                visitQueue.add(neighPos);

                maxDistance = Math.max(maxDistance, distance + 1);
            }

            reachablePositionsCount++;
            // end
        }

        return new Result(reachablePositionsCount,maxDistance);
    }

    private static int[] findStartPos(char[][] map) {
        for (int y = 0; y < map.length; y++){
            char[] row = map[y];
            for (int x = 0; x < map[0].length; x++){
                char c = row[x];
                if (c == START_SYMBOL){
                    return new int[]{x,y};
                }
            }
        }
        throw new IllegalArgumentException("there should be exactly one start point on the map");
    }

    private int[] validateAndParseDims(String input){
        String dimsLine = input.split("\n")[0];

        int[] res = new int[2];
        int next = 0;
        for (String dim : dimsLine.trim().split("\\s+")){
            if (next > 1) {
                throw new IllegalArgumentException("dimensions should be 2 numbers. Found: " + dimsLine);
            }

            res[next] = Integer.parseInt(dim);
            if (res[next] <= 0) { // validate
                throw new IllegalArgumentException("dimensions should be >0. Found: " + dim);
            }

            next++;
        }
        if (next != 2){
            throw new IllegalArgumentException("dimensions should be 2 numbers. Found: " + dimsLine);
        }

        return res;
    }
    private char[][] validateAndParseMap(String input, int h, int w) {
        String[] inputLines = input.split("\n");
        if (inputLines.length - 1 != h) { // validate
            throw new IllegalArgumentException("number of map rows != h: " + inputLines.length + " != " + h);
        }
        String[] rows = Arrays.copyOfRange(inputLines, 1, h + 1);

        char[][] map = new char[h][w];
        for (int y = 0; y < rows.length; y++){
            String row = rows[y];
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

                map[y][x] = c;
            }
        }

        return map;
    }
}
