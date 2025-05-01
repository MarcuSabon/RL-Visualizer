package fr.polytech.mnia;

import de.prob.statespace.State;
import de.prob.statespace.Transition;

import java.util.List;

public interface Environment {
    // Pour Q-learning
    State getState(); 
    List<Transition> getActions(); 
    void apply(Transition action); 
    double getReward(); 
    boolean isTerminal(); 

    // Ajouté pour réinitialiser l'environnement
    void reset();

    // Pour Value/Policy Iteration
    List<State> getAllStates(); 
    List<Transition> getActions(State s); 
    State getNextState(State s, Transition a); 
    double getReward(State s, Transition a, State sPrime); 
    boolean isTerminal(State s); 
}
