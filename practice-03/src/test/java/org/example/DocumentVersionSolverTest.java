package org.example;

import org.example.solver.DocumentVersionSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentVersionSolverTest {

    private final DocumentVersionSolver solver = new DocumentVersionSolver();

    private static void assertResult(DocumentVersionSolver.Result expected,
                                     DocumentVersionSolver.Result actual) {
        assertArrayEquals(expected.order(), actual.order());
        assertEquals(expected.afterX(), actual.afterX());
    }

    @Test
    void solvesExampleFromTask() {
        String input = """
                5 4 1
                0 2
                1 2
                2 3
                2 4
                """;

        assertResult(
                new DocumentVersionSolver.Result(new int[]{0, 1, 2, 4, 3}, 3),
                solver.solve(input)
        );
    }

    @Test
    void keepsLinearChainOrder() {
        String input = """
                4 3 1
                0 1
                1 2
                2 3
                """;

        assertResult(
                new DocumentVersionSolver.Result(new int[]{0, 1, 2, 3}, 2),
                solver.solve(input)
        );
    }

    @Test
    void lastVersionHasNoVersionsAfterIt() {
        String input = """
                3 2 2
                0 1
                1 2
                """;

        assertResult(
                new DocumentVersionSolver.Result(new int[]{0, 1, 2}, 0),
                solver.solve(input)
        );
    }

    @Test
    void reportsAllVersionsAfterFirst() {
        String input = """
                4 2 0
                0 1
                0 2
                """;

        assertResult(
                new DocumentVersionSolver.Result(new int[]{0, 3, 2, 1}, 3),
                solver.solve(input)
        );
    }

    @Test
    void handlesVersionsWithoutDependencies() {
        String input = """
                3 0 1
                """;

        assertResult(
                new DocumentVersionSolver.Result(new int[]{0, 1, 2}, 1),
                solver.solve(input)
        );
    }

    @Test
    void handlesDiamondDependencies() {
        String input = """
                4 4 0
                0 1
                0 2
                1 3
                2 3
                """;

        assertResult(
                new DocumentVersionSolver.Result(new int[]{0, 2, 1, 3}, 3),
                solver.solve(input)
        );
    }

    @Test
    void processesReadyVersionsInFifoOrder() {
        String input = """
                3 1 1
                0 1
                """;

        assertResult(new DocumentVersionSolver.Result(new int[]{0, 2, 1}, 0),
                solver.solve(input));
    }

    @Test
    void handlesParallelDependencies() {
        String input = """
                2 2 0
                0 1
                0 1
                """;

        assertResult(new DocumentVersionSolver.Result(new int[]{0, 1}, 1),
                solver.solve(input));
    }

    @Test
    void rejectsCycles() {
        String input = """
                3 3 0
                0 1
                1 2
                2 1
                """;

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> solver.solve(input));
        assertTrue(error.getMessage().contains("cycle"));
    }
}
