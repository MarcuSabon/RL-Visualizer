package fr.polytech.mnia;

import de.prob.statespace.State;
import de.prob.statespace.Transition;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;


class QLearningAgent extends Agent {
    private final double alpha = 0.1;
    private final double gamma = 0.9;
    private final double epsilon = 0.1;

    private final Map<String, Map<String, Double>> qTable = new HashMap<>();
    private final Random rand = new Random();

    public QLearningAgent(Environment env) {
        super(env);
    }

    public Map<Integer, Double> train(int episodes) {
        Map<Integer, Double> rewardHistory = new LinkedHashMap<>();
    
        for (int ep = 0; ep < episodes; ep++) {
            double totalReward = 0;
            env.reset();
    
            while (!env.isTerminal()) {
                State s = env.getState();
                List<Transition> actions = env.getActions();
                Transition a = selectAction(s, actions);
    
                env.apply(a);
                State sPrime = a.getDestination().explore();
                double reward = env.getReward();
                totalReward += reward;
    
                String stateKey = s.getId();
                String actionKey = a.getId();
                qTable.putIfAbsent(stateKey, new HashMap<>());
                Map<String, Double> stateActions = qTable.get(stateKey);
                double oldQ = stateActions.getOrDefault(actionKey, 0.0);
                double maxQ = getMaxQ(sPrime);
                double newQ = oldQ + alpha * (reward + gamma * maxQ - oldQ);
                stateActions.put(actionKey, newQ);
            }
    
            rewardHistory.put(ep, totalReward);
        }
    
        return rewardHistory;
    }

    public void trainEpisode() {
        env.reset(); // Reset de l'environnement au début de chaque épisode

        while (!env.isTerminal()) {
            State s = env.getState();
            List<Transition> actions = env.getActions();

            // Sélectionner l'action selon la politique epsilon-greedy
            Transition a = selectAction(s, actions);

            // Appliquer la transition et obtenir l'état suivant
            env.apply(a);
            State sPrime = a.getDestination().explore();

            // Récompense associée
            double reward = env.getReward();

            // Mise à jour de la table Q
            String stateKey = s.getId();
            String actionKey = a.getId();

            qTable.putIfAbsent(stateKey, new HashMap<>());
            Map<String, Double> stateActions = qTable.get(stateKey);

            double oldQ = stateActions.getOrDefault(actionKey, 0.0);
            double maxQ = getMaxQ(sPrime);

            // Calcul du nouvel Q
            double newQ = oldQ + alpha * (reward + gamma * maxQ - oldQ);
            stateActions.put(actionKey, newQ);
        }
    }

    @Override
    public Transition chooseAction(State s) {
        List<Transition> actions = env.getActions(s);
        return selectAction(s, actions);
    }

    private Transition selectAction(State s, List<Transition> actions) {
        if (rand.nextDouble() < epsilon) {
            return actions.get(rand.nextInt(actions.size())); // Exploration
        }

        // Exploitation : choisir la meilleure action basée sur la table Q
        String stateKey = s.getId();
        Map<String, Double> stateActions = qTable.getOrDefault(stateKey, new HashMap<>());

        double maxQ = Double.NEGATIVE_INFINITY;
        Transition bestAction = actions.get(0);

        for (Transition a : actions) {
            double q = stateActions.getOrDefault(a.getId(), 0.0);
            if (q > maxQ) {
                maxQ = q;
                bestAction = a;
            }
        }

        return bestAction;
    }

    private double getMaxQ(State s) {
        Map<String, Double> stateActions = qTable.getOrDefault(s.getId(), new HashMap<>());
        return stateActions.values().stream().mapToDouble(v -> v).max().orElse(0.0);
    }
}






















class ValueIterationAgent extends Agent {
    private final double gamma;
    private final double threshold;
    private final Map<State, Double> V = new HashMap<>();
    private final Map<State, Transition> policy = new HashMap<>();

    public ValueIterationAgent(Environment env, double gamma, double threshold) {
        super(env);
        this.gamma = gamma;
        this.threshold = threshold;

        // Initialisation de V pour tous les états à 0
        for (State s : env.getAllStates()) {
            V.put(s, 0.0);
        }
    }

    @Override
    public Map<Integer, Double> train(int maxIterations) {
        Map<Integer, Double> rewards = new LinkedHashMap<>();

        for (int i = 0; i < maxIterations; i++) {
            double delta = 0.0;
            double totalReward = 0.0;
            Map<State, Double> newV = new HashMap<>();

            for (State s : env.getAllStates()) {
                if (env.isTerminal(s)) {
                    newV.put(s, 0.0);  // Valeur fixe pour états terminaux
                    continue;
                }

                double bestValue = -Double.MAX_VALUE;
                Transition bestAction = null;

                for (Transition a : env.getActions(s)) {
                    //System.out.println("Action");
                    State next = env.getNextState(s, a);
                    double reward = env.getReward(s, a, next);
                    double value = reward + gamma * V.getOrDefault(next, 0.0);
                    if (value > bestValue) {
                        bestValue = value;
                        bestAction = a;
                    }
                }

                newV.put(s, bestValue);
                policy.put(s, bestAction);

                delta = Math.max(delta, Math.abs(V.get(s) - bestValue));
                totalReward += bestValue;
            }

            // Mise à jour de V
            V.clear();
            V.putAll(newV);

            rewards.put(i, totalReward);

            System.out.printf("Iteration %d — delta = %.6f\n", i, delta);

            if (delta < threshold) break;
        }

        return rewards;
    }

    @Override
    public Transition chooseAction(State s) {
        return policy.getOrDefault(s, null);
    }
}
























class PolicyIterationAgent extends Agent {
    private final double gamma;
    private final Map<State, Double> V = new HashMap<>();
    private final Map<State, Transition> policy = new HashMap<>();

    public PolicyIterationAgent(Environment env, double gamma) {
        super(env);
        this.gamma = gamma;
    }

    @Override
    public Map<Integer, Double> train(int maxIterations) {
        Map<Integer, Double> rewards = new LinkedHashMap<>();
        List<State> allStates = env.getAllStates();

        // Initialiser la politique arbitrairement
        for (State s : allStates) {
            List<Transition> actions = env.getActions(s);
            if (actions != null && !actions.isEmpty()) {
                policy.put(s, actions.get(0));
            }
        }

        for (int i = 0; i < maxIterations; i++) {
            System.out.println("Itération " + i);
            policyEvaluation(50, allStates);
            boolean stable = policyImprovement(allStates);

            double totalValue = V.values().stream().mapToDouble(Double::doubleValue).sum();
            rewards.put(i, totalValue);
            System.out.println("  → Valeur totale: " + totalValue + " | Politique stable ? " + stable);

            if (stable) {
                System.out.println("Politique convergée à l'itération " + i);
                break;
            }
        }

        return rewards;
    }

    @Override
    public Transition chooseAction(State s) {
        return policy.get(s);
    }

    private void policyEvaluation(int evalIterations, List<State> allStates) {
        for (int i = 0; i < evalIterations; i++) {
            Map<State, Double> newV = new HashMap<>();

            for (State s : allStates) {
                if (env.isTerminal(s)) {
                    newV.put(s, 0.0);
                    continue;
                }

                Transition a = policy.get(s);
                if (a == null) continue;

                State next = env.getNextState(s, a);
                double reward = env.getReward(s, a, next);
                double value = reward + gamma * V.getOrDefault(next, 0.0);
                newV.put(s, value);
            }

            V.clear();
            V.putAll(newV);
        }
    }

    private boolean policyImprovement(List<State> allStates) {
        boolean stable = true;

        for (State s : allStates) {
            if (env.isTerminal(s)) continue;

            List<Transition> actions = env.getActions(s);
            if (actions == null || actions.isEmpty()) continue;

            Transition oldAction = policy.get(s);
            double bestValue = Double.NEGATIVE_INFINITY;
            Transition bestAction = null;

            for (Transition a : actions) {
                State next = env.getNextState(s, a);
                double reward = env.getReward(s, a, next);
                double value = reward + gamma * V.getOrDefault(next, 0.0);

                if (value > bestValue) {
                    bestValue = value;
                    bestAction = a;
                }
            }

            if (bestAction != null && !bestAction.equals(oldAction)) {
                stable = false;
                policy.put(s, bestAction);
            }
        }

        return stable;
    }
}
