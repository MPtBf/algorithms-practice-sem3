package org.example;

import org.example.solver.FlightRouteSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class FlightRouteSolverTest {

    private final FlightRouteSolver solver = new FlightRouteSolver();

    @Test
    void solvesExampleFromTask() {
        String input = """
                4 5 0
                0 1 100
                0 2 20
                2 1 30
                1 3 10
                2 3 100
                """;

        assertArrayEquals(
                new long[]{0, 50, 20, 60},
                solver.solve(input).distances()
        );
    }

    @Test
    void marksUnreachableCitiesAsInf() {
        String input = """
                5 2 0
                0 1 7
                3 4 2
                """;

        assertArrayEquals(
                new long[]{0, 7, FlightRouteSolver.INF, FlightRouteSolver.INF, FlightRouteSolver.INF},
                solver.solve(input).distances()
        );
    }

    @Test
    void choosesIndirectRouteWhenItIsFaster() {
        String input = """
                4 4 0
                0 1 10
                0 2 2
                2 1 3
                1 3 4
                """;

        assertArrayEquals(
                new long[]{0, 5, 2, 9},
                solver.solve(input).distances()
        );
    }

    @Test
    void supportsParallelFlightsAndUsesTheCheapestOne() {
        String input = """
                3 4 0
                0 1 20
                0 1 5
                1 2 3
                0 2 20
                """;

        assertArrayEquals(
                new long[]{0, 5, 8},
                solver.solve(input).distances()
        );
    }

    @Test
    void sourceDistanceIsZero() {
        String input = """
                3 2 1
                1 0 4
                0 2 6
                """;

        assertArrayEquals(
                new long[]{4, 0, 10},
                solver.solve(input).distances()
        );
    }

    @Test
    void handlesZeroWeightFlights() {
        String input = """
                4 4 0
                0 1 0
                1 2 0
                2 3 5
                0 3 10
                """;

        assertArrayEquals(
                new long[]{0, 0, 0, 5},
                solver.solve(input).distances()
        );
    }
}
