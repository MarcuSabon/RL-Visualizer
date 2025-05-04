package fr.polytech.mnia;
import java.util.Map;

import de.prob.statespace.State;
import de.prob.statespace.Transition;

public abstract class Agent {
    protected final Environment env;
    public Agent(Environment env) { this.env = env; }

    public abstract Map<Integer, Double> train(int episodes);

    public abstract Transition chooseAction(State s);
}
