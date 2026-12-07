package org.example;

import org.example.solver.RobotFieldSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RobotFieldSolverTest {

    private final RobotFieldSolver solver = new RobotFieldSolver();

    @Test
    void solvesExampleFromTask() {
        String input = """
                5 6
                S...#.
                ##..#.
                ...##.
                .#....
                ......
                """;

        assertEquals(new RobotFieldSolver.Result(23, 11), solver.solve(input));
    }

    @Test
    void onlyStartIsReachable() {
        String input = """
                3 3
                ###
                #S#
                ###
                """;

        assertEquals(new RobotFieldSolver.Result(1, 0), solver.solve(input));
    }

    @Test
    void walksThroughSingleRow() {
        String input = """
                1 4
                S...
                """;

        assertEquals(new RobotFieldSolver.Result(4, 3), solver.solve(input));
    }

    @Test
    void doesNotCrossWallsAndCountsOnlyReachableRegion() {
        String input = """
                3 4
                S.#.
                ..#.
                ...#
                """;

        assertEquals(new RobotFieldSolver.Result(7, 4), solver.solve(input));
    }

    @Test
    void handlesBranchesAndUsesShortestDistances() {
        String input = """
                3 3
                S..
                .#.
                ...
                """;

        assertEquals(new RobotFieldSolver.Result(8, 4), solver.solve(input));
    }

    @Test
    void rejectsFieldWithoutStart() {
        String input = """
                2 2
                ..
                ##
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsFieldWithMultipleStarts() {
        String input = """
                1 2
                SS
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }
}
