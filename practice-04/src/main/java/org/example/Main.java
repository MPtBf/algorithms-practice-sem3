package org.example;

import org.example.solver.CavePathsSolver;
import org.example.solver.CoinsSolver;
import org.example.solver.KnapsackSolver;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        String caveInput = """
                3 3
                ...
                ##.
                ...
                """;
        CavePathsSolver.Result cave = new CavePathsSolver().solve(caveInput);
        System.out.println("Пути в пещере: " + cave);

        String coinsInput = """
                4 12
                1 4 6 9
                """;
        CoinsSolver.Result coins = new CoinsSolver().solve(coinsInput);
        System.out.println("Монеты: " + coins);

        String knapsackInput = """
                4 6
                2 6
                3 8
                4 9
                1 3
                """;
        KnapsackSolver.Result knapsack = new KnapsackSolver().solve(knapsackInput);
        System.out.println("Рюкзак: value=" + knapsack.value()
                + ", indices=" + Arrays.toString(knapsack.indices()));
    }
}
