package org.example;

import org.example.solver.CavePathsSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CavePathsSolverTest {

    private final CavePathsSolver solver = new CavePathsSolver();

    @Test
    void solvesExampleFromTask() {
        String input = """
                3 3
                ...
                ##.
                ...
                """;

        assertEquals(new CavePathsSolver.Result(1), solver.solve(input));
    }

    @Test
    void singleFreeCellHasSinglePath() {
        String input = """
                1 1
                .
                """;

        assertEquals(new CavePathsSolver.Result(1), solver.solve(input));
    }

    @Test
    void countsTwoPathsInOpenTwoByTwoField() {
        String input = """
                2 2
                ..
                ..
                """;

        assertEquals(new CavePathsSolver.Result(2), solver.solve(input));
    }

    @Test
    void countsSixPathsInOpenThreeByThreeField() {
        String input = """
                3 3
                ...
                ...
                ...
                """;

        assertEquals(new CavePathsSolver.Result(6), solver.solve(input));
    }

    @Test
    void returnsZeroWhenWallSeparatesStartFromFinish() {
        String input = """
                3 3
                ...
                ###
                ...
                """;

        assertEquals(new CavePathsSolver.Result(0), solver.solve(input));
    }

    @Test
    void goesAroundWallOnlyAlongLeftColumn() {
        String input = """
                3 3
                .##
                .##
                ...
                """;

        assertEquals(new CavePathsSolver.Result(1), solver.solve(input));
    }

    @Test
    void countsThreePathsAroundVerticalWall() {
        String input = """
                3 3
                ..#
                ..#
                ...
                """;

        assertEquals(new CavePathsSolver.Result(3), solver.solve(input));
    }

    @Test
    void countsPathsInFieldWithInternalWalls() {
        String input = """
                4 4
                ....
                .#..
                ..#.
                ....
                """;

        assertEquals(new CavePathsSolver.Result(4), solver.solve(input));
    }

    @Test
    void singleRowAndSingleColumnHaveOnePath() {
        String singleRow = """
                1 5
                .....
                """;
        String singleColumn = """
                5 1
                .
                .
                .
                .
                .
                """;

        assertEquals(new CavePathsSolver.Result(1), solver.solve(singleRow));
        assertEquals(new CavePathsSolver.Result(1), solver.solve(singleColumn));
    }

    @Test
    void answerMayExceedIntRange() {
        int size = 21;
        StringBuilder input = new StringBuilder(size + " " + size + "\n");
        for (int row = 0; row < size; row++) {
            input.append(".".repeat(size)).append('\n');
        }

        // C(40, 20) = 137846528820
        assertEquals(new CavePathsSolver.Result(137846528820L), solver.solve(input.toString()));
    }

    @Test
    void rejectsNonPositiveDimensions() {
        String input = """
                0 3
                ...
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsWrongNumberOfRows() {
        String input = """
                3 3
                ...
                ...
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsWrongRowWidth() {
        String input = """
                2 3
                ....
                ...
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsInvalidMapSymbol() {
        String input = """
                2 3
                .x.
                ...
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }
}
