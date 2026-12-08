package org.example;

import org.example.solver.KnapsackSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KnapsackSolverTest {

    private final KnapsackSolver solver = new KnapsackSolver();

    @Test
    void solvesExampleFromTask() {
        String input = """
                4 6
                2 6
                3 8
                4 9
                1 3
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(17, result.value());
        assertArrayEquals(new int[]{0, 1, 3}, result.indices());
    }

    @Test
    void zeroCapacityPicksNothing() {
        String input = """
                3 0
                1 5
                2 6
                3 7
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(0, result.value());
        assertArrayEquals(new int[]{}, result.indices());
    }

    @Test
    void exactFitPicksAllItems() {
        String input = """
                3 6
                2 5
                1 4
                3 6
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(15, result.value());
        assertArrayEquals(new int[]{0, 1, 2}, result.indices());
    }

    @Test
    void skipsItemHeavierThanCapacity() {
        String input = """
                2 5
                10 100
                4 7
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(7, result.value());
        assertArrayEquals(new int[]{1}, result.indices());
    }

    @Test
    void zeroValueItemsAreNotSelected() {
        String input = """
                2 10
                5 0
                3 0
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(0, result.value());
        assertArrayEquals(new int[]{}, result.indices());
    }

    @Test
    void singleItemThatFitsIsSelected() {
        String input = """
                1 5
                3 4
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(4, result.value());
        assertArrayEquals(new int[]{0}, result.indices());
    }

    @Test
    void singleItemHeavierThanCapacityIsNotSelected() {
        String input = """
                1 2
                3 4
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(0, result.value());
        assertArrayEquals(new int[]{}, result.indices());
    }

    @Test
    void greedyByValueIsNotAlwaysOptimal() {
        String input = """
                3 10
                5 10
                4 9
                6 11
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(20, result.value());
        assertArrayEquals(new int[]{1, 2}, result.indices());
    }

    @Test
    void greedyByRatioIsNotAlwaysOptimal() {
        String input = """
                3 100
                51 52
                50 50
                50 50
                """;

        KnapsackSolver.Result result = solver.solve(input);

        assertEquals(100, result.value());
        assertArrayEquals(new int[]{1, 2}, result.indices());
    }

    @Test
    void rejectsNonPositiveWeight() {
        String input = """
                2 5
                0 3
                1 1
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsNegativeValue() {
        String input = """
                2 5
                2 -3
                1 1
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsWrongItemCount() {
        String input = """
                3 5
                1 2
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }
}
