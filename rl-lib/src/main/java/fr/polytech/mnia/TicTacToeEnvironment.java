package fr.polytech.mnia;

import java.util.*;
import de.prob.statespace.*;

public class TicTacToeEnvironment implements Environment {

    private State state;
    private final Runner runner;
    private final Set<State> visitedStates = new HashSet<>();
    private final Map<State, Double> rewardCache = new HashMap<>();
    private final Map<State, Boolean> terminalCache = new HashMap<>();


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

    public Runner getRunner() {
        return runner; 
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
        //System.out.println("Calculating reward for state ");
        if (rewardCache.containsKey(sPrime)) return rewardCache.get(sPrime);
    
        double reward = -0.25;
        try {
            String win0 = sPrime.eval("win(0)").toString();
            String win1 = sPrime.eval("win(1)").toString();
    
            if (win0.equals("TRUE")) reward = 1.0;
            else if (win1.equals("TRUE")) reward = -1.0;
            else if (sPrime.getOutTransitions().isEmpty()) reward = 0.0;
        } catch (Exception e) {
            System.err.println("Erreur dans getReward : " + e.getMessage());
            e.printStackTrace();
        }
    
        rewardCache.put(sPrime, reward);
        System.out.println("Reward for state " + sPrime + ": " + reward);
        return reward;
    }

    
    @Override
    public boolean isTerminal(State s) {
        if (terminalCache.containsKey(s)) return terminalCache.get(s);

        boolean result = true;
        try {
            result = s.eval("win(0)").toString().equals("TRUE")
                || s.eval("win(1)").toString().equals("TRUE")
                || s.getOutTransitions().isEmpty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        terminalCache.put(s, result);
        return result;
    }

    private void exploreAllStates(State root) {
        Queue<State> queue = new LinkedList<>();
        queue.add(root.explore());
        visitedStates.add(root);
    
        while (!queue.isEmpty()) {
            State current = queue.poll().explore();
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
        runner.reset();
        this.state = runner.getState();
        //this.visitedStates.clear();
        this.rewardCache.clear();      // important
        this.terminalCache.clear();    // important
    }
    
    
}
