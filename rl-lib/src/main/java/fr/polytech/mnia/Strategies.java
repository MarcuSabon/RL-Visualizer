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


    private final Map<String, Double> values = new HashMap<>();     // Valeurs estimées (Q)
    private final Map<String, Integer> counts = new HashMap<>();    // Nombre de fois où chaque film est sélectionné

    // === PARAMÈTRES DE LA STRATÉGIE ===
    private final List<String> films;          // Liste des actions possibles (films)
    private final double alpha;                // Taux d’apprentissage (learning rate)
    private final double gamma;                // Facteur de discount (peu utile ici car MAB)
    private final double epsilon;              // Taux d’exploration
    private final Random random = new Random();
    private int iteration = 0;                 // Compteur d'itérations


    public EpsilonGreedyStrategy(List<String> films, double alpha, double epsilon, double gamma) {
        this.films = films;
        this.alpha = alpha;
        this.gamma = gamma;
        this.epsilon = epsilon;


        for (String film : films) {
            values.put(film, 0.0);             // Q(film) = 0 initialement
            counts.put(film, 0);               // Aucun film encore sélectionné
        }
    }

    // === SÉLECTION D’ACTION : EXPLOITATION OU EXPLORATION ===
    @Override
    public String selectFilm() {
        iteration++;
        if (random.nextDouble() < epsilon) {
            // === EXPLORATION ===
            return films.get(random.nextInt(films.size()));
        }

        // === EXPLOITATION ===
        String bestFilm = null;
        double bestValue = -1000000; // Valeur initiale très faible pour forcer la mise à jour
        for (String film : films) {
            if (values.get(film) > bestValue) {
                bestValue = values.get(film);
                bestFilm = film;
            }
        }
        return bestFilm;
    }

    // === MISE À JOUR DE L’ESTIMATION Q POUR UN FILM ===
    @Override
    public void update(String film, int reward) {
        counts.put(film, counts.get(film) + 1); // Incrémentation du compteur

        double oldValue = values.get(film);
        
        double newValue = oldValue + alpha * (reward + gamma * 0 - oldValue);
        values.put(film, newValue);
    }

    // === NOM DE LA STRATÉGIE ===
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

    private final Map<String, Double> values = new HashMap<>();     // Valeurs estimées (moyennes des récompenses)
    private final Map<String, Integer> counts = new HashMap<>();    // Nombre de fois où chaque film a été sélectionné

    private final List<String> films;   // Liste des actions possibles (films)
    private int totalCount = 0;         // Nombre total de sélections (t)
    private int iteration = 0;          // Compteur d’itérations (optionnel)


    public UCBStrategy(List<String> films) {
        this.films = films;
        for (String film : films) {
            values.put(film, 0.0);      // Q(film) initialisé à 0
            counts.put(film, 0);        // Aucun film sélectionné au début
        }
    }

    // === SÉLECTION D’ACTION : UCB ===
    @Override
    public String selectFilm() {
        iteration++;
        totalCount++; 

        // === PHASE D’EXPLORATION INITIALE ===
        for (String film : films) {
            if (counts.get(film) == 0) return film; // Sélectionne chaque film au moins une fois
        }

        // === CALCUL DE UCB POUR CHAQUE ACTION ===
        double logTotal = Math.log(totalCount);
        String bestFilm = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (String film : films) {
            double mean = values.get(film); // Moyenne de récompense estimée
            int count = counts.get(film);
            
            double score = mean + Math.sqrt(2 * logTotal / count);

            // Sélection de l’action avec le score UCB le plus élevé
            if (score > bestScore) {
                bestScore = score;
                bestFilm = film;
            }
        }

        return bestFilm;
    }

    // === MISE À JOUR DE LA MOYENNE DE RÉCOMPENSE POUR UN FILM ===
    @Override
    public void update(String film, int reward) {
        int count = counts.get(film);
        double oldValue = values.get(film);

        // Moyenne incrémentale (sans alpha)
        double newValue = (oldValue * count + reward) / (count + 1);
        values.put(film, newValue);
        counts.put(film, count + 1); // Incrémente le nombre de fois où ce film est sélectionné
    }

    // === NOM DE LA STRATÉGIE ===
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


    private final Map<String, Double> preferences = new HashMap<>();   // h(a) : préférence pour chaque action
    private final Map<String, Double> probabilities = new HashMap<>(); // π(a) : probabilité d'action via softmax

    private final List<String> films;        // Liste des actions possibles
    private final double alpha;              // Taux d'apprentissage
    private final Random random = new Random();

    private double avgReward = 0;            // Moyenne mobile des récompenses pour la normalisation
    private int totalCount = 0;              // Nombre total de sélections
    private int iteration = 0;               // Compteur d’itérations (non essentiel ici)


    public GradientBanditStrategy(List<String> films, double alpha) {
        this.films = films;
        this.alpha = alpha;
        for (String film : films) {
            preferences.put(film, 0.0);                      // h(a) = 0 initialement
            probabilities.put(film, 1.0 / films.size());     // Distribution uniforme au départ
        }
    }

    // === SÉLECTION D’ACTION SELON SOFTMAX(Préférences) ===
    @Override
    public String selectFilm() {
        iteration++;
        updateProbabilities(); 

        // Échantillonnage aléatoire selon la distribution π
        double r = random.nextDouble();
        double cumulative = 0;
        for (String film : films) {
            cumulative += probabilities.get(film);
            if (r < cumulative) return film;
        }

        // Si aucune action n'est sélectionnée, retourne le dernier film
        return films.get(films.size() - 1);
    }

    // === MISE À JOUR DES PRÉFÉRENCES VIA GRADIENT ASCENT ===
    @Override
    public void update(String film, int reward) {
        totalCount++;
        // MAJ moyenne des récompenses 
        avgReward += (reward - avgReward) / totalCount;

        updateProbabilities(); 

        for (String a : films) {
            double p = probabilities.get(a);         
            double h = preferences.get(a);           
            double grad = (a.equals(film) ? 1 : 0) - p; 
            // MAJ des préférences 
            preferences.put(a, h + alpha * (reward - avgReward) * grad);
        }
    }

    // === MISE À JOUR DES PROBABILITÉS VIA SOFTMAX DES PREFERENCES ===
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

    // === NOM DE LA STRATÉGIE ===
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


        // Regarde la convergence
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

        // Regarde la convergence (10mininimum)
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

        // Regarde la convergence
        if (maxChange < convergence && iteration > 10) {
            System.out.printf("Convergence reached at iteration %d.\n", iteration);
            converged = true;
        }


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
        

