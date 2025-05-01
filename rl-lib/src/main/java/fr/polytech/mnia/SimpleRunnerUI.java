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
import de.prob.statespace.State;
import de.prob.statespace.Transition;
import javafx.scene.layout.GridPane;
import javafx.concurrent.Task;
import javafx.application.Platform;

import de.prob.animator.domainobjects.AbstractEvalResult;
import de.prob.animator.domainobjects.IEvalElement;
import java.util.function.Supplier;

import java.util.*;







////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           MAIN EXEC                                            //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////





public class SimpleRunnerUI extends Application {

    private static final int ITERATIONS = 100;
    private static final double convergence_point = 1e-3;
    private static final double alpha = 0.1;
    private final List<String> films = Arrays.asList("A", "B", "C");
    private final List<String> videos = Arrays.asList("Python", "Voyage", "Musique", "Jeux");
    private final Random random = new Random();
    private int currentIteration = 0;
    private SimpleRunner runner;
    private Environment env;
    private Agent agent;
    private Button[][] cells;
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
        tictactoeButton.setOnAction(e -> launchTicTacToe(primaryStage, homeScene));

        homeRoot.getChildren().addAll(title, filmButton, youtubeButton, tictactoeButton);
        primaryStage.setScene(homeScene);
        primaryStage.setTitle("Graphic RL Launcher");
        primaryStage.show();
    }










////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                           LANCER SIMPLE RUNNER                                 //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////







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

        ////////////////////////////////////////////////////////////////////////////////////
        //              SECONDE PAGE / CHOIX STRATEGIE CONVERGENCE                        //
        ////////////////////////////////////////////////////////////////////////////////////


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

        ////////////////////////////////////////////////////////////////////////////////////
        //              SECONDE PAGE / CHOIX STRATEGIE ITERATION                          //
        ////////////////////////////////////////////////////////////////////////////////////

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


////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          LANCER TIKTAKTOE                                      //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////


private void launchTicTacToe(Stage stage, Scene homeScene) {

    try {
        TicTacToeRunner tr = new TicTacToeRunner();
    } catch (Exception e) {
        e.printStackTrace();
        return;
    }

    VBox tttRoot = new VBox(10);
    tttRoot.setAlignment(Pos.CENTER);

    Label title = new Label("Tic-Tac-Toe RL Agents");
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

    Scene tttScene = new Scene(tttRoot, 800, 600);

    Button qLearningButton = new Button("QLearning");
    Button valueIterationButton = new Button("Value Iteration");
    Button policyIterationButton = new Button("Policy Iteration");
    Button backButton = new Button("Retour");

    tttRoot.getChildren().addAll(title, qLearningButton, valueIterationButton, policyIterationButton, backButton);

    qLearningButton.setOnAction(e -> trainAgentWithCharts(stage, "QLearning", () -> {
        env = new TicTacToeEnvironment(new TicTacToeRunner());
        agent = new QLearningAgent(env);
        agent.train(ITERATIONS);
        return Map.of(0, 0.0); // Dummy map to satisfy return type
    }));
    

    // valueIterationButton.setOnAction(e -> trainAgentWithCharts(stage, "Value Iteration", () -> {
    //     env = new TicTacToeEnvironment(new TicTacToeRunner());
    //     agent = new ValueIterationAgent(env, 0.9, convergence_point);
    //     return agent.train(ITERATIONS);
    // }));

    // policyIterationButton.setOnAction(e -> trainAgentWithCharts(stage, "Policy Iteration", () -> {
    //     env = new TicTacToeEnvironment(new TicTacToeRunner());
    //     agent = new PolicyIterationAgent(env, 0.9);
    //     return agent.train(ITERATIONS);
    // }));

    backButton.setOnAction(e -> stage.setScene(homeScene));

    stage.setScene(tttScene);
    stage.setTitle("Strategy Visualizer - TicTacToe");
    stage.show();
}

private void trainAgentWithCharts(Stage stage, String strategyName, Supplier<Map<Integer, Double>> trainingTask) {
    Task<Map<Integer, Double>> task = new Task<>() {
        @Override
        protected Map<Integer, Double> call() {
            return trainingTask.get();
        }
    };

    task.setOnSucceeded(e -> {
        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);

        Label label = new Label("Training Results - " + strategyName);
        label.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        LineChart<Number, Number> lineChart = createChart(task.getValue(), strategyName);
        Map<String, Integer> dummyBar = Map.of("Joueur", 1, "Agent", 1); // Optional: replace with meaningful stats
        BarChart<String, Number> barChart = createBarChart(dummyBar, "Game Statistics");

        Button continueButton = new Button("Jouer contre l'agent");
        continueButton.setOnAction(ev -> launchGameBoard(stage, stage.getScene()));

        root.getChildren().addAll(label, lineChart, barChart, continueButton);
        Scene resultScene = new Scene(root, 800, 600);
        stage.setScene(resultScene);
    });

    new Thread(task).start();
}

private void launchGameBoard(Stage stage, Scene backScene) {
    VBox gameRoot = new VBox(10);
    gameRoot.setAlignment(Pos.CENTER);

    Label title = new Label("Tic-Tac-Toe");
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

    Button humanVsAgentButton = new Button("Jouer contre l'agent");

    humanVsAgentButton.setOnAction(e -> {
        env.reset();
        updateGridFromState(env.getState(), cells);
        displayTicTacToeGame(stage, backScene);
    });

    gameRoot.getChildren().addAll(title, humanVsAgentButton);
    stage.setScene(new Scene(gameRoot, 500, 600));
}

private void displayTicTacToeGame(Stage stage, Scene backScene) {
    VBox gameRoot = new VBox(10);
    gameRoot.setAlignment(Pos.CENTER);

    Label title = new Label("You vs AI");
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

    GridPane grid = new GridPane();
    grid.setAlignment(Pos.CENTER);
    cells = new Button[3][3];

    for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
            Button cell = new Button(" ");
            cell.setPrefSize(80, 80);
            final int x = i + 1;
            final int y = j + 1;
            final Button currentCell = cell;
            cell.setOnAction(e -> handleClick(x, y, currentCell));
            grid.add(cell, j, i);
            cells[i][j] = cell;
        }
    }

    Button back = new Button("Retour");
    back.setOnAction(e -> stage.setScene(backScene));

    gameRoot.getChildren().addAll(title, grid, back);
    stage.setScene(new Scene(gameRoot, 500, 600));
}

private void handleClick(int row, int col, Button cell) {
    if (!cell.getText().equals(" ")) return;

    Transition humanMove = findTransitionForCell(row, col);
    if (humanMove == null) return;

    env.apply(humanMove);
    updateGridFromState(env.getState(), cells);
    if (env.isTerminal()) return;

    Transition aiMove = agent.chooseAction(env.getState());
    if (aiMove != null) {
        env.apply(aiMove);
        updateGridFromState(env.getState(), cells);
    }
}

private Transition findTransitionForCell(int row, int col) {
    return env.getActions().stream()
        .filter(t -> (t.getName().equals("place0") || t.getName().equals("place1")) &&
            t.getParameterPredicate().replaceAll("\\s+", "").contains("(" + row + "," + col + ")"))
        .findFirst()
        .orElse(null);
}


private void updateGridFromState(State s, Button[][] cells) {
    Map<IEvalElement, AbstractEvalResult> values = s.getValues();
    for (int i = 1; i <= 3; i++) {
        for (int j = 1; j <= 3; j++) {
            final int fi = i;
            final int fj = j;
            String key = "case_" + i + "_" + j;
            for (Map.Entry<IEvalElement, AbstractEvalResult> entry : values.entrySet()) {
                if (entry.getKey().getCode().contains(key)) {
                    // valueIterationButton.setOnAction(e -> trainAgentWithCharts(stage, "Value Iteration", () -> {
                    //     env = new TicTacToeEnvironment(new TicTacToeRunner());
                    //     agent = new ValueIterationAgent(env, 0.9, convergence_point);
                    //     return agent.train(ITERATIONS);
                    // }));
                
                    // policyIterationButton.setOnAction(e -> trainAgentWithCharts(stage, "Policy Iteration", () -> {
                    //     env = new TicTacToeEnvironment(new TicTacToeRunner());
                    //     agent = new PolicyIterationAgent(env, 0.9);
                    //     return agent.train(ITERATIONS);
                    // }));
                    String value = entry.getValue().toString();
                    Platform.runLater(() -> cells[fi - 1][fj - 1].setText(value.contains("emp") ? " " : value));
                }
            }
        }
    }
}





////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          LANCER YOUTUBE                                        //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////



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

        ////////////////////////////////////////////////////////////////////////////////////
        //              SECONDE PAGE / CHOIX STRATEGIE CONVERGENCE                        //
        ////////////////////////////////////////////////////////////////////////////////////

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


        ////////////////////////////////////////////////////////////////////////////////////
        //              SECONDE PAGE / CHOIX STRATEGIE ITERATION                          //
        ////////////////////////////////////////////////////////////////////////////////////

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



////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          YOUTUBE CHARTS                                        //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////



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


////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          SIMPLE CHARTS                                         //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////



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


////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          BARCHART CREATION                                     //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////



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


////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                         LINECHART CREATION                                     //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////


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

////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          YOUTUBE DURATION REWARDS                              //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////

    private int getDurationReward(String video) {
        if (currentIteration < 150) {
            if ("Python".equals(video)) {
                return random.nextInt(40);
            } else if ("Voyage".equals(video)) {
                return random.nextInt(60);
            } else if ("Musique".equals(video)) {
                return random.nextInt(100);
            } else if ("Jeux".equals(video)) {
                return random.nextInt(200);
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
