package fr.polytech.mnia;

import javafx.application.Application;
import javafx.stage.Stage;

public class InteractiveTicTacToeFX extends Application {
    private static Environment staticEnv;
    private static Agent staticAgent;

    private Environment env;
    private Agent agent;

    public static void launchGame(Environment env, Agent agent) {
        staticEnv = env;
        staticAgent = agent;
        Application.launch(InteractiveTicTacToeFX.class);
    }

    @Override
    public void start(Stage primaryStage) {
        // Récupération des objets depuis les champs statiques
        this.env = staticEnv;
        this.agent = staticAgent;

        primaryStage.setTitle("Tic Tac Toe - Jouer contre l'agent");
        primaryStage.show();
    }
}
