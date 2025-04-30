package fr.polytech.mnia;

import java.util.*;
import de.prob.statespace.*;

public class TicTacToeEnvironment implements Environment {

    private State state;
    private final Runner runner;
    private final Set<State> visitedStates = new HashSet<>();

    public TicTacToeEnvironment(Runner runner) {
        this.runner = runner;
        this.state = runner.getState();
        exploreAllStates(this.state); 
    }

    @Override
    public State getState() {
        return state;
    }

    @Override
    public List<Transition> getActions() {
        return state.getOutTransitions();
    }

    @Override
    public void apply(Transition action) {
        state = action.getDestination().explore();
    }

    @Override
    public double getReward() {
        return getReward(state, null, state);
    }

    @Override
    public boolean isTerminal() {
        return isTerminal(state);
    }



    @Override
    public List<State> getAllStates() {
        return new ArrayList<>(visitedStates);
    }

    @Override
    public List<Transition> getActions(State s) {
        return s.getOutTransitions();
    }

    @Override
    public State getNextState(State s, Transition a) {
        return a.getDestination().explore();
    }

    @Override
    public double getReward(State s, Transition a, State sPrime) {
        try {
            String win0 = sPrime.eval("win(0)").toString();
            String win1 = sPrime.eval("win(1)").toString();

            if (win0.equals("TRUE")) return 1.0;
            if (win1.equals("TRUE")) return -1.0;
            if (sPrime.getOutTransitions().isEmpty()) return 0.0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -0.25;
    }

    @Override
    public boolean isTerminal(State s) {
        try {
            return s.eval("win(0)").toString().equals("TRUE")
                || s.eval("win(1)").toString().equals("TRUE")
                || s.getOutTransitions().isEmpty();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    private void exploreAllStates(State root) {
        Queue<State> queue = new LinkedList<>();
        queue.add(root);
        visitedStates.add(root);

        while (!queue.isEmpty()) {
            State current = queue.poll();
            for (Transition t : current.getOutTransitions()) {
                State dest = t.getDestination().explore();
                if (visitedStates.add(dest)) {
                    queue.add(dest);
                }
            }
        }
    }

    @Override
    public void reset() {
        runner.reset(); // ou une méthode équivalente pour remettre le jeu à zéro
    }
    
    
}
