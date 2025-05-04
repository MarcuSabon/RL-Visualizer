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
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.scene.control.ProgressBar;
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

     // === PARAMÈTRES GLOBAUX ===
     private static final int ITERATIONS = 100;                      // Nombre d'itérations pour les stratégies
     private static final double convergence_point = 1e-3;           // Point de convergence pour arrêt
     private static final double alpha = 0.1;                        // Taux d'apprentissage
     private double gamma = 0.95;                                    // Facteur de discount
     private double threshold = 1e-4;                                // Seuil pour évaluation convergence
     private Label rewardSumLabel;                                   // Affichage récompenses (non utilisé ici)
     private final List<String> films = Arrays.asList("A", "B", "C"); // Actions disponibles pour bandits "Films"
     private final List<String> videos = Arrays.asList("Python", "Voyage", "Musique", "Jeux"); // Actions disponibles pour bandits "YouTube"
     private final Random random = new Random();
     private int currentIteration = 0;                               // Compteur d'itérations
     private SimpleRunner runner;                                    // Couche d'exécution
     private Environment env;                                        // Environnement de simulation
     private Agent agent;                                            // Agent de RL
     private Button[][] cells;                                       // Grille (utilisée pour Tic-Tac-Toe)
 


    // === MAIN ===
    public static void main(String[] args) {
        launch(args);  // Lancement de l'application JavaFX
    }


     // === FENÊTRE PRINCIPALE ===
    @Override
    public void start(Stage primaryStage) {
        // fermer l'application
        primaryStage.setOnCloseRequest(event -> System.exit(0));

        // Créer la scène d'accueil
        VBox homeRoot = new VBox(10);
        homeRoot.setAlignment(Pos.CENTER);
        Scene homeScene = new Scene(homeRoot, 400, 300);

        Label title = new Label("Bienvenue dans RL Bandits Visualizer");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");


        // Créer les boutons pour chaque application
        Button filmButton = new Button("🎬 Film Bandits");
        Button tictactoeButton = new Button("⭕ Tic-Tac-Toe");
        Button youtubeButton = new Button("📺 YouTube Bandits");

        // Créer les actions pour chaque bouton
        filmButton.setOnAction(e -> launchFilmUI(primaryStage, homeScene));
        youtubeButton.setOnAction(e -> launchYouTube(primaryStage, homeScene));
        tictactoeButton.setOnAction(e -> launchTicTacToe(primaryStage, homeScene));

        // Ajouter les éléments à la scène d'accueil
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

        // Créer la scène pour l'application Simple Runner
        VBox filmRoot = new VBox(10);
        Label title = new Label("Simple Runner - Films");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        filmRoot.setAlignment(Pos.CENTER);
        Scene filmScene = new Scene(filmRoot, 800, 600);
        

        // Créer les boutons pour chaque application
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

            // Créer les boutons pour chaque stratégie
            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");

            // Ajouter les actions pour chaque bouton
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


            // Créer les boutons pour chaque stratégie
            Button epsilonButton = new Button("Epsilon-Greedy");
            Button ucbButton = new Button("UCB");
            Button gradientButton = new Button("Gradient Bandit");
            Button backInner = new Button("Retour");


            // Ajouter les actions pour chaque bouton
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

    VBox root = new VBox(10);
    root.setAlignment(Pos.CENTER);
    root.setPrefSize(800, 600);

    Label title = new Label("Tic-Tac-Toe RL Agents");
    title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");


    // Créer les boutons pour chaque application
    Button qLearningButton = new Button("QLearning");
    Button ValueIterationButton = new Button("ValueIteration");
    Button PolicyIterationButton = new Button("PolicyIteration");
    Button backButton = new Button("Retour");

    Scene tttScene = new Scene(root, 800, 600);


    // Créer les actions pour chaque bouton
    qLearningButton.setOnAction(e -> trainAgent(stage, tttScene, () -> {
        // Créer l'environnement et l'agent
        env = new TicTacToeEnvironment(new TicTacToeRunner());
        exploreEnvironment(env, 200);
        agent = new QLearningAgent(env);
        // Entraîner l'agent
        return agent.train(ITERATIONS);
    }));

    ValueIterationButton.setOnAction(e -> trainAgent(stage, tttScene, () -> {
        env = new TicTacToeEnvironment(new TicTacToeRunner());
        exploreEnvironment(env, 500);
        agent = new ValueIterationAgent(env,gamma,threshold);
        return agent.train(ITERATIONS);
    }));

    PolicyIterationButton.setOnAction(e -> trainAgent(stage, tttScene, () -> {
        env = new TicTacToeEnvironment(new TicTacToeRunner());
        exploreEnvironment(env, 500);
        agent = new PolicyIterationAgent(env,gamma);
        return agent.train(ITERATIONS);
    }));


    backButton.setOnAction(e -> stage.setScene(homeScene));

    root.getChildren().addAll(title, qLearningButton,ValueIterationButton,PolicyIterationButton, backButton);

    stage.setScene(tttScene); // <- reste ici
}


private void trainAgent(Stage stage, Scene previousScene, Supplier<Map<Integer, Double>> train) {

    // Créer une scène de chargement
    VBox loadingScreen = createLoadingScreen("Exploration et entraînement en cours...");
    Scene loadingScene = new Scene(loadingScreen, 800, 600);
    stage.setScene(loadingScene);

    // Créer une tâche pour l'entraînement
    Task<Map<Integer, Double>> task = new Task<>() {
        @Override protected Map<Integer, Double> call() {
            return train.get();
        }
    };

    // Mettre à jour la barre de progression
    task.setOnSucceeded(e -> {
        VBox endScreen = new VBox(10);
        endScreen.setAlignment(Pos.CENTER);
        Label label = new Label("Entraînement terminé !");
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        endScreen.getChildren().add(label);
        stage.setScene(new Scene(endScreen, 600, 400));
    
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(ev -> displayGame(stage, previousScene));
        pause.play();
    });

    // Gérer les erreurs
    task.setOnFailed(e -> {
        task.getException().printStackTrace();
        stage.setScene(previousScene); // ou une scène d'erreur
    });

    new Thread(task).start();
}

// Créer une scène de chargement
private VBox createLoadingScreen(String message) {
    ProgressBar progressBar = new ProgressBar();
    progressBar.setPrefWidth(300);

    Label statusLabel = new Label(message);

    VBox loadingLayout = new VBox(20, statusLabel, progressBar);
    loadingLayout.setAlignment(Pos.CENTER);
    return loadingLayout;
}


// Afficher le jeu
private void displayGame(Stage stage, Scene homeScene) {
    VBox layout = new VBox(10);
    layout.setAlignment(Pos.CENTER);

    GridPane grid = new GridPane();
    grid.setAlignment(Pos.CENTER);
    cells = new Button[3][3];

    // Créer la grille de jeu
    for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
            Button cell = new Button(" ");
            cell.setPrefSize(80, 80);
            final int row = i + 1;
            final int col = j + 1;
            final Button currentCell = cell;

            // Ajouter un gestionnaire d'événements pour chaque cellule
            cell.setOnAction(e -> {
                if (!currentCell.getText().equals(" ") || env.isTerminal()) return;
            
                // Vérifier si la case est déjà occupée
                Transition t = findTransition(row, col);
                env.apply(t);

                // Mettre à jour l'affichage de la grille
                updateGridFromState(env.getState(), cells);
            
                // Vérifier si le jeu est terminé
                if (env.isTerminal()) {
                    showResult(stage);
                } else {
                    // L'IA joue automatiquement après le joueur
                    Platform.runLater(() -> {
                        env.apply(agent.chooseAction(env.getState()));
                        updateGridFromState(env.getState(), cells);
                        if (env.isTerminal()) {
                            showResult(stage);
                        }
                    });
                }
            });

            grid.add(cell, j, i);
            cells[i][j] = cell;
        }
    }


    // Initialisation du jeu
    resetEnvironment(env,cells);



    // Bouton retour
    Button back = new Button("Retour");
    back.setOnAction(e -> launchTicTacToe(stage, homeScene));

    // Bouton rejouer
    Button rejouer = new Button("Rejouer");
    rejouer.setOnAction(e -> {
        resetEnvironment(env, cells);
        updateGridFromState(env.getState(), cells);
    });
    

    layout.getChildren().addAll(grid, rejouer ,back);
    Scene gameScene = new Scene(layout, 400, 450);
    stage.setScene(gameScene);
}






// Réinitialiser l'environnement et la grille
public void resetEnvironment(Environment env, Button[][] cells) {
    env.reset();

    Platform.runLater(() -> {
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {
                cells[i][j].setText(" ");
            }
        }
    });
}

// Trouver la transition correspondant à la case cliquée
private Transition findTransition(int row, int col) {
    return env.getActions().stream()
        .filter(t -> {
            if (!(t.getName().equals("place0") || t.getName().equals("place1"))) return false;
            String predicate = t.getParameterPredicate();


            int x = -1, y = -1;
            try {
                // Extraire les coordonnées xx et yy de la chaîne predicate
                for (String part : predicate.split("&")) {
                    part = part.trim();
                    if (part.startsWith("xx=")) {  
                        x = Integer.parseInt(part.substring(3).trim());
                    } else if (part.startsWith("xx =")) {  
                        x = Integer.parseInt(part.substring(4).trim());
                    } else if (part.startsWith("yy=")) {
                        y = Integer.parseInt(part.substring(3).trim());
                    } else if (part.startsWith("yy =")) {
                        y = Integer.parseInt(part.substring(4).trim());
                    }
                }
            } catch (Exception e) {
                System.err.println("Erreur de parsing: " + predicate);
                return false;
            }

            System.out.println("Parsed: xx = " + x + ", yy = " + y + " | clicked: " + row + "," + col);
            return (x == row && y == col);
        })
        .findFirst()
        .orElse(null);
}

// Mettre à jour la grille à partir de l'état
private void updateGridFromState(State s, Button[][] cells) {
    for (int i = 1; i <= 3; i++) {
        for (int j = 1; j <= 3; j++) {
            final int row = i;
            final int col = j;
            final String expr = "square(" + i + "|->" + j + ")"; // Format ProB standard

            try {
                String val = s.eval(expr).toString().toLowerCase();
                String display = switch (val) {
                    case "0" -> "X";
                    case "1" -> "O";
                    default -> " "; // Gere les erreurs
                };
                Platform.runLater(() -> cells[row - 1][col - 1].setText(display));
            } catch (Exception e) {
                Platform.runLater(() -> cells[row - 1][col - 1].setText(" "));
            }
        }
    }
}

// Afficher le résultat du jeu
private void showResult(Stage stage) {
    String win0 = env.getState().eval("win(0)").toString();
    String win1 = env.getState().eval("win(1)").toString();
    String result = win0.equals("TRUE") ? "Vous gagnez !" :
                    win1.equals("TRUE") ? "L'agent gagne !" :
                    "Match nul !";

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Résultat");
    alert.setHeaderText(null);
    alert.setContentText(result);
    alert.showAndWait();
}



////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////// 
////////////////////////////////////////////////////////////////////////////////////
//                          LANCER YOUTUBE                                        //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////



    private void launchYouTube(Stage stage, Scene homeScene) {

        // Créer la scène pour l'application YouTube
        VBox youtubeRoot = new VBox(10);
        
        Label title = new Label("YouTube Runner - Videos");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        youtubeRoot.setAlignment(Pos.CENTER);
        Scene youtubeScene = new Scene(youtubeRoot, 800, 600);

        // Créer les boutons pour chaque application
        Button convergenceButtonYtb = new Button("Convergence");
        Button iterationButtonYtb = new Button("Iteration");
        Button backButtonYtb = new Button("Retour");

        youtubeRoot.getChildren().addAll(title, convergenceButtonYtb, iterationButtonYtb, backButtonYtb);

        ////////////////////////////////////////////////////////////////////////////////////
        //              SECONDE PAGE / CHOIX STRATEGIE CONVERGENCE                        //
        ////////////////////////////////////////////////////////////////////////////////////

        convergenceButtonYtb.setOnAction(e -> {
            // Réinitialiser la scène
            youtubeRoot.getChildren().clear();

            // Créer un titre pour la nouvelle scène
            Label title_iter_ytb = new Label("YouTube Runner - Videos");
            title_iter_ytb.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            // Créer les boutons pour chaque stratégie
            Button epsilonButtonYtb = new Button("Epsilon-Greedy");
            Button ucbButtonYtb = new Button("UCB");
            Button gradientButtonYtb = new Button("Gradient Bandit");
            Button backInnerYtb = new Button("Retour");


            // Ajouter les actions pour chaque bouton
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

            // Créer les boutons pour chaque stratégie
            Button epsilonButtonYtb = new Button("Epsilon-Greedy");
            Button ucbButtonYtb = new Button("UCB");
            Button gradientButtonYtb = new Button("Gradient Bandit");
            Button backInnerYtb = new Button("Retour");


            // Ajouter les actions pour chaque bouton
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

        // Initialiser le compteur de sélections
        for (String video : videos) {
            selectionCount.put(video, 0);
        }

        // Exécuter la stratégie
        for (int i = 0; i < ITERATIONS; i++) {
            currentIteration = i;
            String chosen = strategy.selectFilm();
            if (chosen == null) break;

            // Simuler la récompense basée sur la durée de la vidéo     
            int reward = getDurationReward(chosen);
            strategy.update(chosen, reward);
            selectionCount.put(chosen, selectionCount.get(chosen) + 1);
            totalReward += reward;
            rewardsOverTime.put(i, totalReward / (i + 1));
        }
        // Créer les graphiques
        LineChart<Number, Number> rewardChart = createChart(rewardsOverTime, strategy.getName());
        BarChart<String, Number> selectionChart = createBarChart(selectionCount, "Selections - " + strategy.getName());

        // Supprimer les anciens graphiques et ajouter les nouveaux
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
        // Exécuter la stratégie
        for (int i = 0; i < ITERATIONS; i++) {
            String chosen = strategy.selectFilm();
            if (chosen == null) break;
            // Simuler la récompense
            // Ici, on suppose que les vidéos A et B rapportent 1, et C rapporte 0
            int reward = (chosen.equals("A") || chosen.equals("B")) ? 1 : 0;
            strategy.update(chosen, reward);
            selectionCount.put(chosen, selectionCount.get(chosen) + 1);
            totalReward += reward;
            rewardsOverTime.put(i, totalReward / (i + 1));
        }
        // Créer les graphiques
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
        // Créer un BarChart avec des axes de type String et Number
        // Utiliser CategoryAxis pour l'axe des catégories (vidéos)
        // et NumberAxis pour l'axe des valeurs (sélections)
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
        // Créer un LineChart avec des axes de type Number
        // Utiliser NumberAxis pour les deux axes
        // (itérations et récompenses)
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


    // Simuler la récompense basée sur la durée de la vidéo
    // Ici, on suppose que les vidéos Python, Voyage, Musique et Jeux rapportent des récompenses différentes
    // selon la durée de la vidéo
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

////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
///                       ENVIRONMENT EXPLORATION                                 //
////////////////////////////////////////////////////////////////////////////////////
////////////////////////////////////////////////////////////////////////////////////
    public void exploreEnvironment(Environment env, int steps) {
        env.reset();
        Random rand = new Random();
        System.out.println("Exploring environment...");
    
        for (int i = 0; i < steps; i++) {
            if (env.isTerminal()) {
                env.reset();
            }
            // Choisir une action aléatoire parmi celles disponibles
            // et l'appliquer à l'environnement
            List<Transition> actions = env.getActions();
            if (actions.isEmpty()) break;
            Transition action = actions.get(rand.nextInt(actions.size()));
            env.apply(action);
        }
    }
    

}
