package fr.polytech.mnia;

import java.util.*;

class EpsilonGreedyStrategy implements BanditStrategy {
    private final Map<String, Double> values = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final List<String> films;
    private final double epsilon, alpha, gamma;
    private final Random random = new Random();

    public EpsilonGreedyStrategy(List<String> films, double epsilon, double alpha, double gamma) {
        this.films = films;
        this.epsilon = epsilon;
        this.alpha = alpha;
        this.gamma = gamma;
        for (String film : films) {
            values.put(film, 0.0);
            counts.put(film, 0);
        }
    }

    @Override
    public String selectFilm() {
        if (random.nextDouble() < epsilon) {
            return films.get(random.nextInt(films.size()));
        }
        return Collections.max(films, Comparator.comparing(values::get));
    }

    @Override
    public void update(String film, int reward) {
        double oldValue = values.get(film);
        double newValue = oldValue + alpha * (reward - oldValue);
        values.put(film, newValue);
        counts.put(film, counts.get(film) + 1);
    }

    @Override
    public String getName() {
        return "Epsilon-Greedy";
    }
}

class UCBStrategy implements BanditStrategy {
    private final Map<String, Double> values = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final List<String> films;
    private int totalCount = 0;

    public UCBStrategy(List<String> films) {
        this.films = films;
        for (String film : films) {
            values.put(film, 0.0);
            counts.put(film, 0);
        }
    }

    @Override
    public String selectFilm() {
        totalCount++;
        for (String film : films) {
            if (counts.get(film) == 0) return film;
        }
        double logTotal = Math.log(totalCount);
        return Collections.max(films, Comparator.comparing(f -> {
            double mean = values.get(f);
            int count = counts.get(f);
            return mean + Math.sqrt(2 * logTotal / count);
        }));
    }

    @Override
    public void update(String film, int reward) {
        int count = counts.get(film);
        double value = values.get(film);
        double newValue = (value * count + reward) / (count + 1);
        values.put(film, newValue);
        counts.put(film, count + 1);
    }

    @Override
    public String getName() {
        return "UCB";
    }
}

class GradientBanditStrategy implements BanditStrategy {
    private final Map<String, Double> preferences = new HashMap<>();
    private final Map<String, Double> probabilities = new HashMap<>();
    private final List<String> films;
    private final double alpha;
    private final Random random = new Random();
    private double avgReward = 0;
    private int totalCount = 0;

    public GradientBanditStrategy(List<String> films, double alpha) {
        this.films = films;
        this.alpha = alpha;
        for (String film : films) {
            preferences.put(film, 0.0);
            probabilities.put(film, 1.0 / films.size());
        }
    }

    @Override
    public String selectFilm() {
        updateProbabilities();
        double r = random.nextDouble();
        double cumulative = 0;
        for (String film : films) {
            cumulative += probabilities.get(film);
            if (r < cumulative) return film;
        }
        return films.get(films.size() - 1); // fallback
    }

    @Override
    public void update(String film, int reward) {
        totalCount++;
        avgReward += (reward - avgReward) / totalCount;
        updateProbabilities();
        for (String a : films) {
            double p = probabilities.get(a);
            double h = preferences.get(a);
            double grad = (a.equals(film) ? 1 : 0) - p;
            preferences.put(a, h + alpha * (reward - avgReward) * grad);
        }
    }

    private void updateProbabilities() {
        double sumExp = films.stream().mapToDouble(f -> Math.exp(preferences.get(f))).sum();
        for (String film : films) {
            double prob = Math.exp(preferences.get(film)) / sumExp;
            probabilities.put(film, prob);
        }
    }

    @Override
    public String getName() {
        return "Gradient Bandit";
    }
}







////////////////////////////////////////////////////////////////////////////////////
//converge
////////////////////////////////////////////////////////////////////////////////////







// class EpsilonGreedyStrategyConverge implements BanditStrategy {
//     private final Map<String, Double> values = new HashMap<>();
//     private final Map<String, Integer> counts = new HashMap<>();
//     private final List<String> films;
//     private final double epsilon, alpha, gamma;
//     private final Random random = new Random();
//     private double lastStdDev = Double.MAX_VALUE;
 

//     public EpsilonGreedyStrategyConverge(List<String> films, double epsilon, double alpha, double gamma) {
//         this.films = films;
//         this.epsilon = epsilon;
//         this.alpha = alpha;
//         this.gamma = gamma;
//         for (String film : films) {
//             values.put(film, 0.0);
//             counts.put(film, 0);
//         }
//     }

//     @Override
//     public String selectFilm() {
//         if (random.nextDouble() < epsilon) {
//             return films.get(random.nextInt(films.size()));
//         }
//         return Collections.max(films, Comparator.comparing(values::get));
        
//     }

//     @Override
//     public void update(String film, int reward) {
//         double oldValue = values.get(film);
//         double newValue = oldValue + alpha * (reward - oldValue);
//         values.put(film, newValue);
//         counts.put(film, counts.get(film) + 1);

//         lastStdDev = computeStdDev(values.values());
//         if (lastStdDev < 0.01) {
//             converged = true;
//         }
//     }
    
//     private double computeStdDev(Collection<Double> vals) {
//         double avg = vals.stream().mapToDouble(v -> v).average().orElse(0);
//         double var = vals.stream().mapToDouble(v -> Math.pow(v - avg, 2)).average().orElse(0);
//         return Math.sqrt(var);
//     }

//     @Override
//     public String getName() {
//         return "Epsilon-Greedy";
//     }
// }





class EpsilonGreedyConvergenceDemo implements BanditStrategy {
    private final Map<String, Double> values = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final List<String> films;
    private final double alpha;
    private final double gamma;
    private final double epsilon;
    private final int maxIterations;
    private final double convergenceThreshold;
    private final Random random = new Random();
    private boolean converged = false;
    private int iteration = 0;

    public EpsilonGreedyConvergenceDemo(List<String> films, double alpha, double gamma, double epsilon, int maxIterations, double convergenceThreshold) {
        this.films = films;
        this.alpha = alpha;
        this.gamma = gamma;
        this.epsilon = epsilon;
        this.maxIterations = maxIterations;
        this.convergenceThreshold = convergenceThreshold;

        for (String film : films) {
            values.put(film, 0.0);
            counts.put(film, 0);
        }
    }

    @Override
    public String selectFilm() {
        if (converged || iteration >= maxIterations) {
            System.out.println("Converged or max iterations reached, no more selections possible.");
            return null;
        }

        iteration++;

        if (random.nextDouble() < epsilon) {
            return films.get(random.nextInt(films.size()));
        }

        return Collections.max(films, Comparator.comparing(values::get));
    }

    @Override
    public void update(String film, int reward) {
        double oldValue = values.get(film);
        double newValue = oldValue + alpha * (reward + gamma * 0 - oldValue);
        values.put(film, newValue);
        counts.put(film, counts.get(film) + 1);

        System.out.printf("Iteration %d: Action = %s, Reward = %d, Values = %s\n",
                iteration, film, reward, values);

        if (Math.abs(newValue - oldValue) < convergenceThreshold) {
            System.out.printf("Convergence reached at iteration %d.\n", iteration);
            converged = true;
        }
    }

    @Override
    public String getName() {
        return "Epsilon-Greedy-Convergence";
    }

    public void printFinalResults() {
        System.out.println("\nFinal Values:");
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            System.out.printf("%s: %.4f\n", entry.getKey(), entry.getValue());
        }

        System.out.println("\nNumber of times each movie was recommended:");
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            System.out.printf("%s: %d\n", entry.getKey(), entry.getValue());
        }
    }

    public boolean hasConverged() {
        return converged;
    }

    public int getIteration() {
        return iteration;
    }
} 





// class UCBStrategyConverge extends UCBStrategy {
//     private final Map<String, Double> values = new HashMap<>();
//     private final Map<String, Integer> counts = new HashMap<>();
//     private final List<String> films;
//     private int totalCount = 0;
//     private double lastStdDev = Double.MAX_VALUE;

//     public UCBStrategyConverge(List<String> films) {
//         this.films = films;
//         for (String film : films) {
//             values.put(film, 0.0);
//             counts.put(film, 0);
//         }
//     }

//     @Override
//     public String selectFilm() {
//         if (hasConverged()) return null;
//         totalCount++;
//         for (String film : films) {
//             if (counts.get(film) == 0) return film;
//         }
//         double logTotal = Math.log(totalCount);
//         return Collections.max(films, Comparator.comparing(f -> {
//             double mean = values.get(f);
//             int count = counts.get(f);
//             return mean + Math.sqrt(2 * logTotal / count);
//         }));
//     }

//     @Override
//     public void update(String film, int reward) {
//         int count = counts.get(film);
//         double value = values.get(film);
//         double newValue = (value * count + reward) / (count + 1);
//         values.put(film, newValue);
//         counts.put(film, count + 1);
//         lastStdDev = computeStdDev(values.values());
//     }

//     private boolean hasConverged() {
//         return lastStdDev < 0.01;
//     }

//     private double computeStdDev(Collection<Double> vals) {
//         double avg = vals.stream().mapToDouble(v -> v).average().orElse(0);
//         double var = vals.stream().mapToDouble(v -> Math.pow(v - avg, 2)).average().orElse(0);
//         return Math.sqrt(var);
//     }

//     @Override
//     public String getName() {
//         return "UCB";
//     }
// }

// class GradientBanditStrategyConverge implements BanditStrategy {
//     private final Map<String, Double> preferences = new HashMap<>();
//     private final Map<String, Double> probabilities = new HashMap<>();
//     private final List<String> films;
//     private final double alpha;
//     private final Random random = new Random();
//     private double avgReward = 0;
//     private int totalCount = 0;
//     private double lastStdDev = Double.MAX_VALUE;

//     public GradientBanditStrategyConverge(List<String> films, double alpha) {
//         this.films = films;
//         this.alpha = alpha;
//         for (String film : films) {
//             preferences.put(film, 0.0);
//             probabilities.put(film, 1.0 / films.size());
//         }
//     }

//     @Override
//     public String selectFilm() {
//         if (hasConverged()) return null;
//         updateProbabilities();
//         double r = random.nextDouble();
//         double cumulative = 0;
//         for (String film : films) {
//             cumulative += probabilities.get(film);
//             if (r < cumulative) return film;
//         }
//         return films.get(films.size() - 1);
//     }

//     @Override
//     public void update(String film, int reward) {
//         totalCount++;
//         avgReward += (reward - avgReward) / totalCount;
//         updateProbabilities();
//         for (String a : films) {
//             double p = probabilities.get(a);
//             double h = preferences.get(a);
//             double grad = (a.equals(film) ? 1 : 0) - p;
//             preferences.put(a, h + alpha * (reward - avgReward) * grad);
//         }
//         lastStdDev = computeStdDev(probabilities.values());
//     }

//     private void updateProbabilities() {
//         double sumExp = films.stream().mapToDouble(f -> Math.exp(preferences.get(f))).sum();
//         for (String film : films) {
//             double prob = Math.exp(preferences.get(film)) / sumExp;
//             probabilities.put(film, prob);
//         }
//     }

//     private boolean hasConverged() {
//         return lastStdDev < 0.01;
//     }

//     private double computeStdDev(Collection<Double> vals) {
//         double avg = vals.stream().mapToDouble(v -> v).average().orElse(0);
//         double var = vals.stream().mapToDouble(v -> Math.pow(v - avg, 2)).average().orElse(0);
//         return Math.sqrt(var);
//     }

//     @Override
//     public String getName() {
//         return "Gradient Bandit";
//     }
// }        

