package fr.polytech.mnia;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;

/*
 * Cette classe illustre l'exécution de SimpleRL.mch
 */
public class SimpleRunner extends Runner {
    /*
     * Le constructeur lance ProB sur la machine SimpleRL.mch
     * et initialise la machine
     */

    private static final double epsilon = 0.15;
    private static final double alpha = 0.1;
    private static final double gamma = 0.9;
    private static final int iterations = 100;

    private HashMap<String, Integer> counter_films;
    private HashMap<String, Double> ratio_films;

    public SimpleRunner() throws Exception {
        super("/Simple/SimpleRL.mch");
        this.initialise();

        String[] films = { "A", "B", "C" };
        counter_films = new HashMap<>();
        ratio_films = new HashMap<>();
        // On initialise les tableaux
        for (String film : films) {
            counter_films.put(film, 0); // -> dictionnaire pour compter les films obtenus
            ratio_films.put(film, 0.0); // -> dictionnaire pour calculer le ratio des films
        }
    }

    public void epsilonGreedy() throws Exception {
        System.out.println("<========  EPSILON GREEDY  ========>\n");
        for (int i = 0; i < iterations; i++) {
            String film = chooseFilm();

            // -> mettre a jour les tableaux de conteurs et de ratio
            counter_films.put(film, counter_films.get(film) + 1);
            // on check si c'est une recompense
            int reward = getReward(film);
            // on met a jour le ratio
            ratio_films.put(film, ratio_films.get(film) + alpha * (reward + gamma * 0 - ratio_films.get(film)));
            System.out.printf("Iteration n°%d : Choosen film : %s\n", i,film);
        }
        System.out.println("\n\nResults :");
        System.out.printf("\n\n-----------------------------------\n"
                        + "|  Films  |   Ratio    |  Counts  |\n"
                        + "-----------------------------------\n");
        for(String film : ratio_films.keySet()){
            System.out.printf( "|    %s    |   %.3f    |    %d    |\n"
             +                 "-----------------------------------\n", film, ratio_films.get(film), counter_films.get(film));
        }
                       
    }

    public String chooseFilm() {
        List<String> films = new ArrayList<>(ratio_films.keySet());
        if (Math.random() < epsilon) {
            return films.get(new Random().nextInt(films.size()));
        }

        String bestFilm = films.get(0);
        for (String film : films) {
            if (ratio_films.get(film) > ratio_films.get(bestFilm)) {
                bestFilm = film;
            }
        }
        return bestFilm;
    }

    public int getReward(String film) {
        if (film.equals("A") || film.equals("B")) {
            return 1;
        } else {
            return 0;
        }
    }

    /*
     * La méthode execSequence donne un exemple d'interaction avec l'animateur étape
     * par étape. A chaque étape on affiche l'état et les transitions
     * déclenchables dans cet état.
     */
    public void execSequence() throws Exception {
        // Here we start the animation

        epsilonGreedy();

        this.state = state.perform("choose", "film = A").explore();
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

        state = state.perform("choose", "film = B").explore();
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

        state = state.perform("choose", "film = C").explore();
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

        state = state.perform("choose", "film = A").explore();
        animator.printState(state);
        animator.printActions(state.getOutTransitions());

        // ici on explore la transition à l'indice 2
        this.showTransition(state.getOutTransitions().get(2));
    }

}