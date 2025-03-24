package fr.polytech.mnia;

import java.util.*;

public class SimpleRunner extends Runner {
    private static final double EPSILON = 0.2; // Taux d'exploration
    private static final double ALPHA = 0.1; // Taux d'apprentissage
    private static final double GAMMA = 0.9; // Facteur d'actualisation
    private static final int ITERATIONS = 100; // Nombre d'itérations
    
    private Map<String, Double> values;
    private Map<String, Integer> counts;

    public SimpleRunner() throws Exception {
        super("/Simple/SimpleRL.mch");
        this.initialise();
        
        values = new HashMap<>();
        counts = new HashMap<>();
        
        for (String film : Arrays.asList("A", "B", "C")) {
            values.put(film, 0.0); // Valeurs initiales
            counts.put(film, 0); // Compteurs d'occurrences
        }
    }

    public void runEpsilonGreedy() throws Exception {
        for (int i = 1; i <= ITERATIONS; i++) {
            // Choix du film selon la politique epsilon-greedy
            String film = chooseAction();
            
            // Mise à jour du compteur
            counts.put(film, counts.get(film) + 1);
            
            // Récupération de la récompense
            double reward = getReward(film);
            
            // Mise à jour de la valeur estimée
            values.put(film, values.get(film) + ALPHA * (reward + GAMMA * 0 - values.get(film)));
            
            // Affichage des résultats de l'itération
            System.out.printf("Itération %d: Film choisi = %s, Récompense = %.1f, Valeurs = %s\n", 
                              i, film, reward, values);
        }
        printFinalResults();
    }

    private String chooseAction() {
        if (Math.random() < EPSILON) {
            // Exploration : choisir un film aléatoire
            List<String> films = new ArrayList<>(values.keySet());
            return films.get(new Random().nextInt(films.size()));
        } else {
            // Exploitation : choisir le film avec la plus grande valeur estimée
            return values.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
        }
    }

    private double getReward(String film) throws Exception {
        this.state = state.perform("choose", "film = " + film).explore();
        if (film.equals("A") || film.equals("B")) {
            return 1.0; // L'utilisateur aime ces films
        } else {
            return 0.0; // L'utilisateur n'aime pas C
        }
    }

    private void printFinalResults() {
        System.out.println("\n===== Résultats finaux =====");
        for (String film : values.keySet()) {
            System.out.printf("Film: %s | Valeur estimée: %.4f | Nombre de choix: %d\n", 
                              film, values.get(film), counts.get(film));
        }
    }

    public void execSequence() throws Exception {
        // System.out.println("\nDébut de la séquence de tests...");
        // for (String film : Arrays.asList("A", "B", "C", "A", "B", "C", "A")) {
        //     state = state.perform("choose", "film = " + film).explore();
        //     System.out.println("\nL'utilisateur a choisi le film : " + film);
        //     System.out.println("État actuel du système :");
        //     animator.printState(state);
        //     System.out.println("Actions possibles après ce choix :");
        //     animator.printActions(state.getOutTransitions());
        // }
        runEpsilonGreedy();
        
        System.out.println("\nSimulation terminée. Voici la transition observée :");
        this.showTransition(state.getOutTransitions().get(2));
    }
}