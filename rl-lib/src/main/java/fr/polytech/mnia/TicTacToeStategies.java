package fr.polytech.mnia;

import de.prob.statespace.State;
import de.prob.statespace.Transition;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;








////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           Qlearning                                            //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////







class QLearningAgent extends Agent {
    // [PARAMÈTRES RL] Taux d’apprentissage, facteur de discount, taux d’exploration
    private final double alpha = 0.1;
    private final double gamma = 0.9;
    private final double epsilon = 0.1;

    // [Q-TABLE] Table des valeurs Q : état → (action → valeur Q)
    private final Map<String, Map<String, Double>> qTable = new HashMap<>();
    private final Random rand = new Random();

    public QLearningAgent(Environment env) {
        super(env); // [HERITAGE] Appel au constructeur parent avec l’environnement
    }

    // [ENTRAÎNEMENT COMPLET] Entraîne sur plusieurs épisodes, retourne l'historique des récompenses
    public Map<Integer, Double> train(int episodes) {
        Map<Integer, Double> rewardHistory = new LinkedHashMap<>();
    
        for (int ep = 0; ep < episodes; ep++) {
            double totalReward = 0;
            env.reset(); // [RESET] Réinitialisation de l’environnement
    
            while (!env.isTerminal()) { // [BOUCLE ÉPISODE]
                State s = env.getState(); // [ÉTAT COURANT]
                List<Transition> actions = env.getActions(); // [ACTIONS DISPONIBLES]
                Transition a = selectAction(s, actions); // [CHOIX ACTION]
    
                env.apply(a); // [APPLICATION ACTION]
                State sPrime = a.getDestination().explore(); // [NOUVEL ÉTAT]
                double reward = env.getReward(); // [RÉCOMPENSE]
                totalReward += reward;

                // [CLÉS ÉTAT-ACTION]
                String stateKey = s.getId();
                String actionKey = a.getId();

                // [INITIALISATION SI INEXISTANT]
                qTable.putIfAbsent(stateKey, new HashMap<>());
                Map<String, Double> stateActions = qTable.get(stateKey);

                // [MISE À JOUR Q] Règle de Bellman
                double oldQ = stateActions.getOrDefault(actionKey, 0.0);
                double maxQ = getMaxQ(sPrime);
                double newQ = oldQ + alpha * (reward + gamma * maxQ - oldQ);
                stateActions.put(actionKey, newQ);
            }
    
            rewardHistory.put(ep, totalReward); // [STATISTIQUES]
        }
    
        return rewardHistory;
    }

    // [ENTRAÎNEMENT UNIQUE] Un seul épisode (utile pour boucle graphique ou test)
    public void trainEpisode() {
        env.reset();

        while (!env.isTerminal()) {
            State s = env.getState();
            List<Transition> actions = env.getActions();
            Transition a = selectAction(s, actions);

            env.apply(a);
            State sPrime = a.getDestination().explore();
            double reward = env.getReward();

            String stateKey = s.getId();
            String actionKey = a.getId();

            qTable.putIfAbsent(stateKey, new HashMap<>());
            Map<String, Double> stateActions = qTable.get(stateKey);

            double oldQ = stateActions.getOrDefault(actionKey, 0.0);
            double maxQ = getMaxQ(sPrime);
            double newQ = oldQ + alpha * (reward + gamma * maxQ - oldQ);
            stateActions.put(actionKey, newQ);
        }
    }

    // [POLITIQUE] Choix d’action par l’agent (appelé par l’interface ou simulateur)
    @Override
    public Transition chooseAction(State s) {
        List<Transition> actions = env.getActions(s);
        return selectAction(s, actions);
    }

    // [STRATÉGIE EPSILON-GREEDY] Exploration aléatoire ou exploitation de Q
    private Transition selectAction(State s, List<Transition> actions) {
        if (rand.nextDouble() < epsilon) {
            return actions.get(rand.nextInt(actions.size())); // [EXPLORATION]
        }

        // [EXPLOITATION] Sélection de la meilleure action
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

    // [UTILITAIRE] Valeur Q maximale dans l’état donné (utilisé dans Bellman)
    private double getMaxQ(State s) {
        Map<String, Double> stateActions = qTable.getOrDefault(s.getId(), new HashMap<>());
        return stateActions.values().stream().mapToDouble(v -> v).max().orElse(0.0);
    }
}













////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           ValueIteration                                       //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////








class ValueIterationAgent extends Agent {
    private final double gamma;                       
    private final double threshold;                    
    private final Map<State, Double> V = new HashMap<>();      
    private final Map<State, Transition> policy = new HashMap<>(); 

    public ValueIterationAgent(Environment env, double gamma, double threshold) {
        super(env);
        this.gamma = gamma;
        this.threshold = threshold;

        // [INITIALISATION]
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

            // [BOUCLE PRINCIPALE] sur tous les états
            for (State s : env.getAllStates()) {
                if (env.isTerminal(s)) {
                    newV.put(s, 0.0);      // [ÉTAT TERMINAL] valeur fixée à 0
                    continue;
                }

                double bestValue = -Double.MAX_VALUE;
                Transition bestAction = null;

                // [RECHERCHE] de la meilleure action a* en maximisant :
                for (Transition a : env.getActions(s)) {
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

                delta = Math.max(delta, Math.abs(V.get(s) - bestValue)); // [ÉCART MAX]
                totalReward += bestValue;
            }

            // [ACTUALISATION] de la fonction de valeur V
            V.clear();
            V.putAll(newV);


            rewards.put(i, totalReward);

            System.out.printf("Iteration %d — delta = %.6f\n", i, delta);

            // [CONVERGENCE] arrêt si variation trop faible
            if (delta < threshold) break;
        }

        return rewards;
    }

    @Override
    public Transition chooseAction(State s) {
        return policy.getOrDefault(s, null); 
    }
}












////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          policy Iteration                                      //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////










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
        List<State> allStates = env.getAllStates(); // [TOUS LES ÉTATS] accessibles

        // [INITIALISATION] Politique arbitraire : première action de chaque état
        for (State s : allStates) {
            List<Transition> actions = env.getActions(s);
            if (actions != null && !actions.isEmpty()) {
                policy.put(s, actions.get(0));
            }
        }

        // [BOUCLE PRINCIPALE] Alternance évaluation / amélioration
        for (int i = 0; i < maxIterations; i++) {
            System.out.println("Itération " + i);

            policyEvaluation(50, allStates); 
            boolean stable = policyImprovement(allStates); // [AMÉLIORATION]

            // [STATISTIQUE] Somme des valeurs pour analyse
            double totalValue = V.values().stream().mapToDouble(Double::doubleValue).sum();
            rewards.put(i, totalValue);
            System.out.println("  → Valeur totale: " + totalValue + " | Politique stable ? " + stable);

            if (stable) {
                System.out.println("Politique convergée à l'itération " + i);
                break; // [CONVERGENCE] arrêt si la politique est stable
            }
        }

        return rewards; 
    }

    @Override
    public Transition chooseAction(State s) {
        return policy.get(s); 
    }

    // [POLICY EVALUATION] Approximation de V(s) pour la politique courante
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
                newV.put(s, value); // [MISE À JOUR] V(s)
            }

            V.clear(); // [ACTUALISATION DES VALEURS]
            V.putAll(newV);
        }
    }

    // [POLICY IMPROVEMENT] Met à jour la politique en choisissant la meilleure action
    private boolean policyImprovement(List<State> allStates) {
        boolean stable = true;

        for (State s : allStates) {
            if (env.isTerminal(s)) continue;

            List<Transition> actions = env.getActions(s);
            if (actions == null || actions.isEmpty()) continue;

            Transition oldAction = policy.get(s); // [ACTION ACTUELLE]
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

            // [MISE À JOUR] si meilleure action trouvée
            if (bestAction != null && !bestAction.equals(oldAction)) {
                stable = false; 
                policy.put(s, bestAction);
            }
        }

        return stable; 
    }
}
