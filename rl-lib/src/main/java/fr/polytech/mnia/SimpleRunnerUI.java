package fr.polytech.mnia;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.*;

public class SimpleRunnerUI extends Application {

    private static final int ITERATIONS = 300;
    private static final double convergence_point = 1e-3;
    private static final double alpha = 0.1;
    private final List<String> films = Arrays.asList("A", "B", "C");

    private SimpleRunner runner;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            runner = new SimpleRunner();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        primaryStage.setOnCloseRequest(event -> {
            System.exit(0);
        });
        VBox root = new VBox(10);

        Button epsilonButton = new Button("Epsilon-Greedy");
        Button ucbButton = new Button("UCB");
        Button gradientButton = new Button("Gradient Bandit");

        epsilonButton.setOnAction(e -> runAndPlot(new EpsilonGreedyStrategy(films, alpha, 0.15, 0.9), root));
        ucbButton.setOnAction(e -> runAndPlot(new UCBStrategy(films), root));
        gradientButton.setOnAction(e -> runAndPlot(new GradientBanditStrategy(films, alpha), root));

        root.getChildren().addAll(epsilonButton, ucbButton, gradientButton);

        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.setTitle("Bandit Strategy Visualizer");
        primaryStage.show();
    }

    private void runAndPlot(BanditStrategy strategy, VBox root) {
        Map<Integer, Double> rewardsOverTime = new TreeMap<>();
        Map<String, Integer> selectionCount = new HashMap<>();
        double totalReward = 0;

        for (String film : films) {
            selectionCount.put(film, 0);
        }

        for (int i = 0; i < ITERATIONS; i++) {
            String chosen = strategy.selectFilm();
            if (chosen == null) break;
            int reward = (chosen.equals("A") || chosen.equals("B")) ? 1 : 0;
            strategy.update(chosen, reward);
            selectionCount.put(chosen, selectionCount.get(chosen) + 1);
            totalReward += reward;
            rewardsOverTime.put(i, totalReward / (i + 1));
        }

        LineChart<Number, Number> chart = createChart(rewardsOverTime, strategy.getName());
        root.getChildren().removeIf(node -> node instanceof LineChart);
        root.getChildren().add(chart);
    }

    private LineChart<Number, Number> createChart(Map<Integer, Double> data, String title) {
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Iterations");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Mean Reward");

        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Convergence Curve - " + title);

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Mean Reward");

        for (Map.Entry<Integer, Double> entry : data.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        lineChart.getData().add(series);
        return lineChart;
    }
}
