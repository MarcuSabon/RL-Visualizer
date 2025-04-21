package fr.polytech.mnia;

import javafx.application.Application;
import javafx.geometry.Pos;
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
    private final List<String> videos = Arrays.asList("Python", "Voyage", "Musique", "Jeux");
    private final Random random = new Random();
    private int currentIteration = 0;
    private SimpleRunner runner;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setOnCloseRequest(event -> System.exit(0));

        VBox homeRoot = new VBox(10);
        homeRoot.setAlignment(Pos.CENTER);
        Scene homeScene = new Scene(homeRoot, 400, 300);

        Button filmButton = new Button("🎬 Film Bandits");
        Button tictactoeButton = new Button("⭕ Tic-Tac-Toe");
        Button youtubeButton = new Button("📺 YouTube Bandits");

        filmButton.setOnAction(e -> launchFilmUI(primaryStage, homeScene));
        youtubeButton.setOnAction(e -> launchYouTube(primaryStage, homeScene));
        tictactoeButton.setOnAction(e -> launchTicTacToe());
        

        homeRoot.getChildren().addAll(filmButton, tictactoeButton, youtubeButton);
        primaryStage.setScene(homeScene);
        primaryStage.setTitle("Graphic RL Launcher");
        primaryStage.show();
    }

    private void launchFilmUI(Stage stage, Scene homeScene) {
        try {
            SimpleRunner runner = new SimpleRunner();
            runner.execSequence();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        VBox filmRoot = new VBox(10);
        filmRoot.setAlignment(Pos.CENTER);
        Scene filmScene = new Scene(filmRoot, 800, 600);

        Button convergenceButton = new Button("Convergence");
        Button iterationButton = new Button("Iteration");
        Button backButton = new Button("Retour");

        filmRoot.getChildren().addAll(convergenceButton, iterationButton, backButton);

        convergenceButton.setOnAction(e -> {
            filmRoot.getChildren().clear();
            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");

            epsilonButton.setOnAction(ev -> runAndPlot(new EpsilonGreedyConvergence(films, alpha, 0.9, 0.15, ITERATIONS, convergence_point), filmRoot));
            ucbButton.setOnAction(ev -> runAndPlot(new UCBStrategyConvergence(films, ITERATIONS, convergence_point), filmRoot));
            gradientButton.setOnAction(ev -> runAndPlot(new GradientBanditStrategyConvergence(films, alpha, ITERATIONS, convergence_point), filmRoot));
            backInner.setOnAction(ev -> launchFilmUI(stage, homeScene));

            filmRoot.getChildren().addAll(epsilonButton, ucbButton, gradientButton, backInner);
        });

        iterationButton.setOnAction(e -> {
            filmRoot.getChildren().clear();
            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");

            epsilonButton.setOnAction(ev -> runAndPlot(new EpsilonGreedyStrategy(films, alpha, 0.15, 0.9), filmRoot));
            ucbButton.setOnAction(ev -> runAndPlot(new UCBStrategy(films), filmRoot));
            gradientButton.setOnAction(ev -> runAndPlot(new GradientBanditStrategy(films, alpha), filmRoot));
            backInner.setOnAction(ev -> launchFilmUI(stage, homeScene));

            filmRoot.getChildren().addAll(epsilonButton, ucbButton, gradientButton, backInner);
        });

        backButton.setOnAction(e -> stage.setScene(homeScene));

        stage.setScene(filmScene);
        stage.setTitle("Strategy Visualizer - Films");
        stage.show();
    }

    private void launchTicTacToe() {
        try {
            TicTacToeRunner tr = new TicTacToeRunner();
            tr.execSequence();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void launchYouTube(Stage stage, Scene homeScene) {
        try {
            YouTubeRunner yt = new YouTubeRunner();
            yt.execSequence();
        } catch (Exception e) {
            e.printStackTrace();
        }

        VBox youtubeRoot = new VBox(10);
        youtubeRoot.setAlignment(Pos.CENTER);
        Scene youtubeScene = new Scene(youtubeRoot, 800, 600);

        Button convergenceButton = new Button("Convergence");
        Button iterationButton = new Button("Iteration");
        Button backButton = new Button("Retour");

        youtubeRoot.getChildren().addAll(convergenceButton, iterationButton, backButton);

        convergenceButton.setOnAction(e -> {
            youtubeRoot.getChildren().clear();
            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");

            epsilonButton.setOnAction(ev -> runAndPlotYoutube(new EpsilonGreedyConvergence(videos, alpha, 0.9, 0.15, ITERATIONS, convergence_point), youtubeRoot));
            ucbButton.setOnAction(ev -> runAndPlotYoutube(new UCBStrategyConvergence(videos, ITERATIONS, convergence_point), youtubeRoot));
            gradientButton.setOnAction(ev -> runAndPlotYoutube(new GradientBanditStrategyConvergence(videos, alpha, ITERATIONS, convergence_point), youtubeRoot));
            backInner.setOnAction(ev -> launchFilmUI(stage, homeScene));

            youtubeRoot.getChildren().addAll(epsilonButton, ucbButton, gradientButton, backInner);
        });

        iterationButton.setOnAction(e -> {
            youtubeRoot.getChildren().clear();
            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");

            epsilonButton.setOnAction(ev -> runAndPlotYoutube(new EpsilonGreedyStrategy(videos, alpha, 0.15, 0.9), youtubeRoot));
            ucbButton.setOnAction(ev -> runAndPlotYoutube(new UCBStrategy(videos), youtubeRoot));
            gradientButton.setOnAction(ev -> runAndPlotYoutube(new GradientBanditStrategy(videos, alpha), youtubeRoot));
            backInner.setOnAction(ev -> launchFilmUI(stage, homeScene));

            youtubeRoot.getChildren().addAll(epsilonButton, ucbButton, gradientButton, backInner);
        });

        backButton.setOnAction(e -> stage.setScene(homeScene));

        stage.setScene(youtubeScene);
        stage.setTitle("Strategy Visualizer - Videos");
        stage.show();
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

    private void runAndPlotYoutube(BanditStrategy strategy, VBox root) {
        Map<Integer, Double> rewardsOverTime = new TreeMap<>();
        Map<String, Integer> selectionCount = new HashMap<>();
        double totalReward = 0;
    
        for (String video : videos) {
            selectionCount.put(video, 0);
        }
    
        for (int i = 0; i < ITERATIONS; i++) {
            currentIteration = i;
            String chosen = strategy.selectFilm();
            if (chosen == null) break;
    
            int reward = getDurationReward(chosen);
            strategy.update(chosen, reward);
            selectionCount.put(chosen, selectionCount.get(chosen) + 1);
            totalReward += reward;
            rewardsOverTime.put(i, totalReward / (i + 1));
        }
    
        LineChart<Number, Number> chart = createChart(rewardsOverTime, strategy.getName());
        root.getChildren().removeIf(node -> node instanceof LineChart);
        root.getChildren().add(chart);
    }
    private int getDurationReward(String video) {
        if (currentIteration < 5000) {
            if ("Python".equals(video)) {
                return random.nextInt(40);
            } else if ("Voyage".equals(video)) {
                return random.nextInt(60);
            } else if ("Musique".equals(video)) {
                return random.nextInt(100);
            } else if ("Jeux".equals(video)) {
                return random.nextInt(100);
            }
        } else {
            if ("Python".equals(video)) {
                return random.nextInt(100);
            } else if ("Voyage".equals(video)) {
                return random.nextInt(50);
            } else if ("Musique".equals(video)) {
                return random.nextInt(50);
            } else if ("Jeux".equals(video)) {
                return random.nextInt(100);
            }
        }
        return 0;
    }
    
    
}
