package org.example;

import org.example.solver.CoinsSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CoinsSolverTest {

    private final CoinsSolver solver = new CoinsSolver();

    @Test
    void solvesExampleFromTask() {
        String input = """
                4 12
                1 4 6 9
                """;

        assertEquals(new CoinsSolver.Result(2), solver.solve(input));
    }

    @Test
    void zeroSumNeedsNoCoins() {
        String input = """
                1 0
                5
                """;

        assertEquals(new CoinsSolver.Result(0), solver.solve(input));
    }

    @Test
    void returnsMinusOneWhenSumIsImpossible() {
        String input = """
                1 3
                2
                """;

        assertEquals(new CoinsSolver.Result(-1), solver.solve(input));
    }

    @Test
    void usesSingleNominalManyTimes() {
        String input = """
                1 9
                3
                """;

        assertEquals(new CoinsSolver.Result(3), solver.solve(input));
    }

    @Test
    void greedyChoiceIsNotAlwaysOptimal() {
        String input = """
                3 6
                1 3 4
                """;

        assertEquals(new CoinsSolver.Result(2), solver.solve(input));
    }

    @Test
    void prefersFewerLargeCoins() {
        String input = """
                3 11
                1 5 6
                """;

        assertEquals(new CoinsSolver.Result(2), solver.solve(input));
    }

    @Test
    void ignoresNominalsLargerThanSum() {
        String input = """
                2 5
                10 1
                """;

        assertEquals(new CoinsSolver.Result(5), solver.solve(input));
    }

    @Test
    void handlesMaximumSumWithUnitNominal() {
        String input = """
                1 100000
                1
                """;

        assertEquals(new CoinsSolver.Result(100000), solver.solve(input));
    }

    @Test
    void rejectsNonPositiveNominal() {
        String input = """
                2 5
                1 0
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsNegativeSum() {
        String input = """
                1 -1
                1
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }

    @Test
    void rejectsWrongNominalCount() {
        String input = """
                3 5
                1 2
                """;

        assertThrows(IllegalArgumentException.class, () -> solver.solve(input));
    }
}
