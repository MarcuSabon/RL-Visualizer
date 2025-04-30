package fr.polytech.mnia;

import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class LoadingScreen {
    private Stage stage;
    private ProgressBar progressBar;

    public LoadingScreen() {
        stage = new Stage();
        progressBar = new ProgressBar(0);
        StackPane root = new StackPane();
        root.getChildren().add(progressBar);
        Scene scene = new Scene(root, 300, 100);
        stage.setScene(scene);
        stage.setTitle("Entraînement en cours...");
    }

    public void show() {
        stage.show();
    }

    public void close() {
        stage.close();
    }

    public void updateProgress(int progress, int total) {
        double progressPercentage = (double) progress / total;
        progressBar.setProgress(progressPercentage);
    }
}
