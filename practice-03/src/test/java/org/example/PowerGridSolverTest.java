package org.example;

import org.example.solver.PowerGridSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PowerGridSolverTest {

    private final PowerGridSolver solver = new PowerGridSolver();

    @Test
    void solvesExampleFromTask() {
        String input = """
                5 7
                0 1 1
                0 2 1
                1 2 1
                1 3 2
                2 4 2
                3 4 2
                0 4 10
                """;

        assertEquals(new PowerGridSolver.Result(6, 4), solver.solve(input));
    }

    @Test
    void singleCityNeedsNoCables() {
        String input = """
                1 0
                """;

        assertEquals(new PowerGridSolver.Result(0, 0), solver.solve(input));
    }

    @Test
    void twoCitiesConnectedByOneCable() {
        String input = """
                2 1
                0 1 7
                """;

        assertEquals(new PowerGridSolver.Result(7, 1), solver.solve(input));
    }

    @Test
    void choosesCheapestCables() {
        String input = """
                3 3
                0 1 4
                1 2 3
                0 2 10
                """;

        assertEquals(new PowerGridSolver.Result(7, 2), solver.solve(input));
    }

    @Test
    void ignoresExpensiveEdgeThatClosesCycle() {
        String input = """
                4 5
                0 1 1
                1 2 1
                2 3 1
                3 0 1
                0 2 100
                """;

        assertEquals(new PowerGridSolver.Result(3, 3), solver.solve(input));
    }

    @Test
    void equalWeightsGiveSameCostRegardlessOfEdgeOrder() {
        String firstOrder = """
                4 4
                0 1 2
                1 2 2
                2 3 2
                3 0 2
                """;
        String secondOrder = """
                4 4
                3 0 2
                0 1 2
                2 3 2
                1 2 2
                """;

        assertEquals(new PowerGridSolver.Result(6, 3), solver.solve(firstOrder));
        assertEquals(new PowerGridSolver.Result(6, 3), solver.solve(secondOrder));
    }

    @Test
    void usesCheapestOfParallelCables() {
        String input = """
                3 4
                0 1 5
                0 1 1
                1 2 2
                0 2 10
                """;

        assertEquals(new PowerGridSolver.Result(3, 2), solver.solve(input));
    }

    @Test
    void rejectsDisconnectedGraph() {
        String input = """
                3 1
                0 1 5
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }
}
