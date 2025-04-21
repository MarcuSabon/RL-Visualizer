package fr.polytech.mnia;

import java.util.*;

public class YouTubeRunner extends Runner {

    private static final int ITERATIONS = 10000;    
    private static final double convergence_point = 1e-3;
    private static final double alpha = 0.1;
    private final List<String> videos = Arrays.asList("Python", "Voyage", "Musique", "Jeux");
    private final Random random = new Random();
    private int currentIteration = 0;

    public YouTubeRunner() throws Exception {
        super("/Simple/YouTube.mch");
        this.initialise();
    }

    public void runComparaison() throws Exception {
        List<BanditStrategy> strategies = List.of(
            new EpsilonGreedyStrategy(videos, alpha, 0.15, 0.9),
            new UCBStrategy(videos),
            new GradientBanditStrategy(videos, alpha),
            new EpsilonGreedyConvergence(videos, alpha, 0.9, 0.15, ITERATIONS, convergence_point),
            new UCBStrategyConvergence(videos, ITERATIONS, convergence_point),
            new GradientBanditStrategyConvergence(videos, alpha, ITERATIONS, convergence_point)
        );

        for (BanditStrategy strategy : strategies) {
            runStrategy(strategy);
        }
    }

    private void runStrategy(BanditStrategy strategy) {
        Map<String, Integer> selectionCount = new HashMap<>();
        double totalReward = 0;
        int iterationsDone = 0;
        currentIteration = 0;

        for (String video : videos) {
            selectionCount.put(video, 0);
        }

        for (int i = 0; i < ITERATIONS; i++) {
            currentIteration = i;
            String chosen = strategy.selectFilm();
            if (chosen == null) break;

            int reward = getDurationReward(chosen);
            strategy.update(chosen, reward);

            selectionCount.put(chosen, selectionCount.get(chosen) + 1);
            totalReward += reward;
            iterationsDone++;
        }

        System.out.printf("\nResults for strategy: %s\n", strategy.getName());
        System.out.printf("----------------------------------------------------------\n");
        System.out.printf("%-10s | %-10s | %-10s\n", "Vidéo", "% Choisie", "Count");
        System.out.printf("----------------------------------------------------------\n");
        for (String video : videos) {
            int count = selectionCount.get(video);
            double percent = (count * 100.0) / iterationsDone;
            System.out.printf("%-10s | %-10.2f | %-10d\n", video, percent, count);
        }
        System.out.printf("Durée moyenne regardée : %.2f%%\n", totalReward / iterationsDone);
    }

    private int getDurationReward(String video) {
        if (currentIteration < 5000) {
            if ("Python".equals(video)) {
                return random.nextInt(40); // Faible au début
            } else if ("Voyage".equals(video)) {
                return random.nextInt(60);
            } else if ("Musique".equals(video)) {
                return random.nextInt(100); // Populaire
            } else if ("Jeux".equals(video)) {
                return random.nextInt(100);
            }
        } else {
            if ("Python".equals(video)) {
                return random.nextInt(100); // Devient populaire
            } else if ("Voyage".equals(video)) {
                return random.nextInt(50);
            } else if ("Musique".equals(video)) {
                return random.nextInt(50); // Devient moins regardée
            } else if ("Jeux".equals(video)) {
                return random.nextInt(100);
            }
        }
        return 0;
    }

    public void execSequence() throws Exception {
        runComparaison();
    }
}    
