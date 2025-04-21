package fr.polytech.mnia;

import java.util.*;

public class SimpleRunner extends Runner {

    private static final int ITERATIONS = 10000;
    private static final double convergence_point = 1e-3;
    private static final double alpha = 0.1;
    private final List<String> films = Arrays.asList("A", "B", "C");

    public SimpleRunner() throws Exception {
        super("/Simple/SimpleRL.mch");
        this.initialise();
    }

    public void runComparaison() throws Exception {
        List<BanditStrategy> strategies = List.of(
            new EpsilonGreedyStrategy(films, alpha, 0.15, 0.9),
            new UCBStrategy(films),
            new GradientBanditStrategy(films, alpha),
            new EpsilonGreedyConvergence(films, alpha, 0.9, 0.15, ITERATIONS, convergence_point),
            new UCBStrategyConvergence(films,ITERATIONS, convergence_point),
            new GradientBanditStrategyConvergence(films,alpha, ITERATIONS, convergence_point)
        );

        for (BanditStrategy strategy : strategies) {
            runStrategy(strategy);
        }
    }

    private void runStrategy(BanditStrategy strategy) {
        Map<String, Integer> selectionCount = new HashMap<>();
        double totalReward = 0;

        for (String film : films) {
            selectionCount.put(film, 0);
        }

        for (int i = 0; i < ITERATIONS; i++) {
            String chosen = strategy.selectFilm();
            
            if (chosen == null) break;
            int reward = getReward(chosen);
            strategy.update(chosen, reward);
            selectionCount.put(chosen, selectionCount.get(chosen) + 1);
            totalReward += reward;
        }

        System.out.printf("\nResults for strategy: %s\n", strategy.getName());
        System.out.printf("----------------------------------------------------\n");
        System.out.printf("%-10s | %-10s | %-10s\n", "Film", "% Chosen", "Count");
        System.out.printf("----------------------------------------------------\n");




        for (String film : films) {
            int count = selectionCount.get(film);
            double percent = (count * 100.0) / ITERATIONS;
            System.out.printf("%-10s | %-10.2f | %-10d\n", film, percent, count);
            
        }
        System.out.printf("----------------------------------------------------\n\n");

        System.out.printf("Mean reward: %.3f\n", totalReward / ITERATIONS);
    }

    private int getReward(String film) {
        return (film.equals("A") || film.equals("B")) ? 1 : 0;
    }

    public void execSequence() throws Exception {

        runComparaison();

        // Here we start the animation

        //epsilonGreedy();


    }
} 
