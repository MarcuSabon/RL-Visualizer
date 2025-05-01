package fr.polytech.mnia;

import java.util.*;



////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           EPSILON GREEDY                                       //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////





class EpsilonGreedyStrategy implements BanditStrategy {
    private final Map<String, Double> values = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final List<String> films;
    private final double alpha, gamma, epsilon;
    private final Random random = new Random();
    private int iteration = 0;

    public EpsilonGreedyStrategy(List<String> films, double alpha, double epsilon, double gamma) {
        this.films = films;
        this.alpha = alpha;
        this.gamma = gamma;
        this.epsilon = epsilon;
        for (String film : films) {
            values.put(film, 0.0);
            counts.put(film, 0);
        }
    }

    @Override
    public String selectFilm() {
        iteration++;
        if (random.nextDouble() < epsilon) {
            return films.get(random.nextInt(films.size()));
        }
        String bestFilm = null;
        double bestValue = -1000000;
        for (String film : films) {
            if (values.get(film) > bestValue) {
                bestValue = values.get(film);
                bestFilm = film;
            }
        }
        return bestFilm;
    }

    @Override
    public void update(String film, int reward) {
        counts.put(film, counts.get(film) + 1);
        double oldValue = values.get(film);
        double newValue = oldValue + alpha * (reward + gamma * 0 - oldValue);
        values.put(film, newValue);

        // System.out.printf("Iteration %d: Action = %s, Reward = %d, Values = %s\n",
        //         iteration, film, reward, values);
    }

    @Override
    public String getName() {
        return "Epsilon-Greedy";
    }
}       



////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           UCB                                                  //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////



class UCBStrategy implements BanditStrategy {
    private final Map<String, Double> values = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final List<String> films;
    private int totalCount = 0;
    private int iteration = 0;

    public UCBStrategy(List<String> films) {
        this.films = films;
        for (String film : films) {
            values.put(film, 0.0);
            counts.put(film, 0);
        }
    }

    @Override
    public String selectFilm() {
        iteration++;
        totalCount++;

        for (String film : films) {
            if (counts.get(film) == 0) return film;
        }

        double logTotal = Math.log(totalCount);
        String bestFilm = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (String film : films) {
            double mean = values.get(film);
            int count = counts.get(film);
            double score = mean + Math.sqrt(2 * logTotal / count);
            if (score > bestScore) {
                bestScore = score;
                bestFilm = film;
            }
        }

        return bestFilm;
    }

    @Override
    public void update(String film, int reward) {
        int count = counts.get(film);
        double oldValue = values.get(film);
        double newValue = (oldValue * count + reward) / (count + 1);
        values.put(film, newValue);
        counts.put(film, count + 1);
    }

    @Override
    public String getName() {
        return "UCB";
    }
}





////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           GRADIENT BANDIT                                      //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////



class GradientBanditStrategy implements BanditStrategy {
    private final Map<String, Double> preferences = new HashMap<>();
    private final Map<String, Double> probabilities = new HashMap<>();
    private final List<String> films;
    private final double alpha;
    private final Random random = new Random();
    private double avgReward = 0;
    private int totalCount = 0;
    private int iteration = 0;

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
        iteration++;
        updateProbabilities();
        double r = random.nextDouble();
        double cumulative = 0;
        for (String film : films) {
            cumulative += probabilities.get(film);
            if (r < cumulative) return film;
        }
        return films.get(films.size() - 1);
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

        // System.out.printf("Iteration %d: Action = %s, Reward = %d, Preferences = %s, Probabilities = %s\n",
        //         iteration, film, reward, preferences, probabilities);
    }

    private void updateProbabilities() {
        double sumExp = 0;
        for (String film : films) {
            sumExp += Math.exp(preferences.get(film));
        }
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
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           CONVERGENCE STRATEGIES                               //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////




////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           EPSILON GREEDY                                       //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////








class EpsilonGreedyConvergence implements BanditStrategy {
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

    public EpsilonGreedyConvergence(List<String> films, double alpha, double gamma, double epsilon, int maxIterations, double convergenceThreshold) {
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

        // System.out.printf("Iteration %d: Action = %s, Reward = %d, Values = %s\n",
        //         iteration, film, reward, values);

        if (Math.abs(newValue - oldValue) < convergenceThreshold) {
            System.out.printf("Convergence reached at iteration %d.\n", iteration);
            converged = true;
        }
    }

    @Override
    public String getName() {
        return "Epsilon-Greedy-Convergence";
    }

    public boolean hasConverged() {
        return converged;
    }

    public int getIteration() {
        return iteration;
    }
} 


////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           UCB                                                  //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////


class UCBStrategyConvergence implements BanditStrategy {
    private final Map<String, Double> values = new HashMap<>();
    private final Map<String, Double> previousValues = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();
    private final List<String> films;
    private final int maxIterations;
    private final double convergenceThreshold;
    private int totalCount = 0;
    private int iteration = 0;
    private boolean converged = false;

    public UCBStrategyConvergence(List<String> films, int maxIterations, double convergenceThreshold) {
        this.films = films;
        this.maxIterations = maxIterations;
        this.convergenceThreshold = convergenceThreshold;
        for (String film : films) {
            values.put(film, 0.0);
            previousValues.put(film, Double.MAX_VALUE);  // pour forcer un 1er écart élevé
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
        totalCount++;

        for (String film : films) {
            if (counts.get(film) == 0) return film; // exploration obligatoire
        }

        double logTotal = Math.log(totalCount);
        String bestFilm = null;
        double bestScore = -1000000;

        for (String film : films) {
            double mean = values.get(film);
            int count = counts.get(film);
            double score = mean + Math.sqrt(2 * logTotal / count);
            if (score > bestScore) {
                bestScore = score;
                bestFilm = film;
            }
        }

        return bestFilm;
    }

    @Override
    public void update(String film, int reward) {
        int count = counts.get(film);
        double oldValue = values.get(film);
        double newValue = (oldValue * count + reward) / (count + 1);

        previousValues.put(film, oldValue);
        values.put(film, newValue);
        counts.put(film, count + 1);

        if (totalCount > 10 && hasConverged()) {
            converged = true;
            System.out.printf("Convergence reached at iteration %d.\n", iteration);
        }
    }

    private boolean hasConverged() {
        for (String film : films) {
            double prev = previousValues.getOrDefault(film, 0.0);
            double curr = values.get(film);
            if (Math.abs(curr - prev) > convergenceThreshold) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getName() {
        return "UCB-Convergence";
    }
}


////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           GRADIENT BANDIT                                      //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////


class GradientBanditStrategyConvergence implements BanditStrategy {
    private final Map<String, Double> preferences = new HashMap<>();
    private final Map<String, Double> probabilities = new HashMap<>();
    private final List<String> films;
    private final double alpha;
    private final int maxIterations;
    private final double convergence;
    private final Random random = new Random();
    private double avgReward = 0;
    private int totalCount = 0;
    private int iteration = 0;
    private boolean converged = false;

    public GradientBanditStrategyConvergence(List<String> films, double alpha, int maxIterations, double convergence) {
        this.films = films;
        this.alpha = alpha;
        this.maxIterations = maxIterations;
        this.convergence = convergence;
        for (String film : films) {
            preferences.put(film, 0.0);
            probabilities.put(film, 1.0 / films.size());
        }
    }

    @Override
    public String selectFilm() {
        if (converged || iteration >= maxIterations) {
            System.out.println("Converged or max iterations reached, no more selections possible.");
            return null;
        }
        iteration++;
        updateProbabilities();

        double r = random.nextDouble();
        double cumulative = 0;
        for (String film : films) {
            cumulative += probabilities.get(film);
            if (r < cumulative) return film;
        }
        return films.get(films.size() - 1);
    }

    @Override
    public void update(String film, int reward) {
        totalCount++;
        avgReward += (reward - avgReward) / totalCount;
        updateProbabilities();

        double maxChange = 0;
        for (String a : films) {
            double p = probabilities.get(a);
            double h = preferences.get(a);
            double grad = (a.equals(film) ? 1 : 0) - p;
            double newH = h + alpha * (reward - avgReward) * grad;
            maxChange = Math.max(maxChange, Math.abs(newH - h));
            preferences.put(a, newH);
        }

        if (maxChange < convergence && iteration > 10) {
            System.out.printf("Convergence reached at iteration %d.\n", iteration);
            converged = true;
        }

        // System.out.printf("Iteration %d: Action = %s, Reward = %d, Preferences = %s, Probabilities = %s\n",
        //         iteration, film, reward, preferences, probabilities);
    }

    private void updateProbabilities() {
        double sumExp = 0;
        for (String film : films) {
            sumExp += Math.exp(preferences.get(film));
        }
        for (String film : films) {
            double prob = Math.exp(preferences.get(film)) / sumExp;
            probabilities.put(film, prob);
        }
    }

    @Override
    public String getName() {
        return "Gradient Bandit-Convergence";
    }
}
        

