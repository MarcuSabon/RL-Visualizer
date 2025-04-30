package fr.polytech.mnia;

import de.prob.statespace.State;
import de.prob.statespace.Transition;

public abstract class Agent {
    protected final Environment env;
    public Agent(Environment env) { this.env = env; }

    public abstract void train(int episodesOrIterations);
    public abstract Transition chooseAction(State s);
}
