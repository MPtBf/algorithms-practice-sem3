package org.example;

import org.example.solver.DocumentVersionSolver;
import org.example.solver.FlightRouteSolver;
import org.example.solver.PowerGridSolver;
import org.example.solver.RobotFieldSolver;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        String robotInput = """
                5 6
                S...#.
                ##..#.
                ...##.
                .#....
                ......
                """;
        RobotFieldSolver.Result robot = new RobotFieldSolver().solve(robotInput);
        System.out.println("Робот: " + robot);

        String flightInput = """
                4 5 0
                0 1 100
                0 2 20
                2 1 30
                1 3 10
                2 3 100
                """;
        FlightRouteSolver.Result flights = new FlightRouteSolver().solve(flightInput);
        System.out.println("Авиарейсы: " + Arrays.toString(flights.distances()));

        String powerInput = """
                5 7
                0 1 1
                0 2 1
                1 2 1
                1 3 2
                2 4 2
                3 4 2
                0 4 10
                """;
        PowerGridSolver.Result power = new PowerGridSolver().solve(powerInput);
        System.out.println("Электросеть: " + power);

        String documentInput = """
                5 4 1
                0 2
                1 2
                2 3
                2 4
                """;
        DocumentVersionSolver.Result documents = new DocumentVersionSolver().solve(documentInput);
        System.out.println("Версии документа: order=" + Arrays.toString(documents.order())
                + ", afterX=" + documents.afterX());
    }
}
