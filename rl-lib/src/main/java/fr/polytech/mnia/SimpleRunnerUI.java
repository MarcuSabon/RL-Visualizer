package fr.polytech.mnia;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.layout.HBox;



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

        Label title = new Label("Bienvenue dans RL Bandits Visualizer");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button filmButton = new Button("🎬 Film Bandits");
        Button tictactoeButton = new Button("⭕ Tic-Tac-Toe");
        Button youtubeButton = new Button("📺 YouTube Bandits");

        filmButton.setOnAction(e -> launchFilmUI(primaryStage, homeScene));
        youtubeButton.setOnAction(e -> launchYouTube(primaryStage, homeScene));
        tictactoeButton.setOnAction(e -> launchTicTacToe());

        homeRoot.getChildren().addAll(title, filmButton, youtubeButton, tictactoeButton);
        primaryStage.setScene(homeScene);
        primaryStage.setTitle("Graphic RL Launcher");
        primaryStage.show();
    }


















    private void launchFilmUI(Stage stage, Scene homeScene) {
        try {
            SimpleRunner runner = new SimpleRunner();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        VBox filmRoot = new VBox(10);
        
        Label title = new Label("Simple Runner - Films");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        filmRoot.setAlignment(Pos.CENTER);
        Scene filmScene = new Scene(filmRoot, 800, 600);

        Button convergenceButton = new Button("Convergence");
        Button iterationButton = new Button("Iteration");
        Button backButton = new Button("Retour");

        filmRoot.getChildren().addAll(title, convergenceButton, iterationButton, backButton);

        convergenceButton.setOnAction(e -> {
            filmRoot.getChildren().clear();

            Label title_iter_simple = new Label("Simple Runner - Films");
            title_iter_simple.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");

            epsilonButton.setOnAction(ev -> runAndPlot(new EpsilonGreedyConvergence(films, alpha, 0.9, 0.15, ITERATIONS, convergence_point), filmRoot));
            ucbButton.setOnAction(ev -> runAndPlot(new UCBStrategyConvergence(films, ITERATIONS, convergence_point), filmRoot));
            gradientButton.setOnAction(ev -> runAndPlot(new GradientBanditStrategyConvergence(films, alpha, ITERATIONS, convergence_point), filmRoot));
            backInner.setOnAction(ev -> launchFilmUI(stage, homeScene));

            filmRoot.getChildren().addAll(title_iter_simple,epsilonButton, ucbButton, gradientButton, backInner);
        });

        iterationButton.setOnAction(e -> {
            filmRoot.getChildren().clear();

            Label title_conv_simple = new Label("Simple Runner - Films");
            title_conv_simple.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");

            epsilonButton.setOnAction(ev -> runAndPlot(new EpsilonGreedyStrategy(films, alpha, 0.15, 0.9), filmRoot));
            ucbButton.setOnAction(ev -> runAndPlot(new UCBStrategy(films), filmRoot));
            gradientButton.setOnAction(ev -> runAndPlot(new GradientBanditStrategy(films, alpha), filmRoot));
            backInner.setOnAction(ev -> launchFilmUI(stage, homeScene));

            filmRoot.getChildren().addAll(title_conv_simple,epsilonButton, ucbButton, gradientButton, backInner);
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
        VBox youtubeRoot = new VBox(10);
        
        Label title = new Label("YouTube Runner - Videos");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        youtubeRoot.setAlignment(Pos.CENTER);
        Scene youtubeScene = new Scene(youtubeRoot, 800, 600);

        Button convergenceButtonYtb = new Button("Convergence");
        Button iterationButtonYtb = new Button("Iteration");
        Button backButtonYtb = new Button("Retour");

        youtubeRoot.getChildren().addAll(title, convergenceButtonYtb, iterationButtonYtb, backButtonYtb);

        convergenceButtonYtb.setOnAction(e -> {
            youtubeRoot.getChildren().clear();

            Label title_iter_ytb = new Label("YouTube Runner - Videos");
            title_iter_ytb.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            Button epsilonButtonYtb = new Button("Epsilon-Greedy");
            Button ucbButtonYtb = new Button("UCB");
            Button gradientButtonYtb = new Button("Gradient Bandit");
            Button backInnerYtb = new Button("Retour");

            epsilonButtonYtb.setOnAction(ev -> runAndPlotYoutube(new EpsilonGreedyConvergence(videos, alpha, 0.9, 0.15, ITERATIONS, convergence_point), youtubeRoot));
            ucbButtonYtb.setOnAction(ev -> runAndPlotYoutube(new UCBStrategyConvergence(videos, ITERATIONS, convergence_point), youtubeRoot));
            gradientButtonYtb.setOnAction(ev -> runAndPlotYoutube(new GradientBanditStrategyConvergence(videos, alpha, ITERATIONS, convergence_point), youtubeRoot));
            backInnerYtb.setOnAction(ev -> launchYouTube(stage, homeScene));

            youtubeRoot.getChildren().addAll(title_iter_ytb,epsilonButtonYtb, ucbButtonYtb, gradientButtonYtb, backInnerYtb);
        });

        iterationButtonYtb.setOnAction(e -> {
            youtubeRoot.getChildren().clear();

            Label title_conv_ytb = new Label("YouTube Runner - Videos");
            title_conv_ytb.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");


            Button epsilonButtonYtb = new Button("Epsilon-Greedy");
            Button ucbButtonYtb = new Button("UCB");
            Button gradientButtonYtb = new Button("Gradient Bandit");
            Button backInnerYtb = new Button("Retour");

            epsilonButtonYtb.setOnAction(ev -> runAndPlotYoutube(new EpsilonGreedyStrategy(videos, alpha, 0.15, 0.9), youtubeRoot));
            ucbButtonYtb.setOnAction(ev -> runAndPlotYoutube(new UCBStrategy(videos), youtubeRoot));
            gradientButtonYtb.setOnAction(ev -> runAndPlotYoutube(new GradientBanditStrategy(videos, alpha), youtubeRoot));
            backInnerYtb.setOnAction(ev -> launchYouTube(stage, homeScene));

            youtubeRoot.getChildren().addAll(title_conv_ytb,epsilonButtonYtb, ucbButtonYtb, gradientButtonYtb, backInnerYtb);
        });

        backButtonYtb.setOnAction(e -> stage.setScene(homeScene));

        stage.setScene(youtubeScene);
        stage.setTitle("Strategy Visualizer - Videos");
        stage.show();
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

        LineChart<Number, Number> rewardChart = createChart(rewardsOverTime, strategy.getName());
        BarChart<String, Number> selectionChart = createBarChart(selectionCount, "Selections - " + strategy.getName());

        root.getChildren().removeIf(node -> node instanceof LineChart || node instanceof BarChart || node instanceof HBox);
        HBox charts = new HBox(10, rewardChart, selectionChart);
        charts.setAlignment(Pos.CENTER);
        root.getChildren().add(charts);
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

        LineChart<Number, Number> rewardChart = createChart(rewardsOverTime, strategy.getName());
        BarChart<String, Number> selectionChart = createBarChart(selectionCount, "Selections - " + strategy.getName());

        root.getChildren().removeIf(node -> node instanceof LineChart || node instanceof BarChart || node instanceof HBox);
        HBox charts = new HBox(10, rewardChart, selectionChart);
        charts.setAlignment(Pos.CENTER);
        root.getChildren().add(charts);
    }

    private BarChart<String, Number> createBarChart(Map<String, Integer> data, String title) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Video");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Selections");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle(title);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Count");

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        barChart.getData().add(series);
        return barChart;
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


    private int getDurationReward(String video) {
        if (currentIteration < 150) {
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
