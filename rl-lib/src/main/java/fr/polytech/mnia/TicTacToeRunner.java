package fr.polytech.mnia;

import de.prob.animator.domainobjects.AbstractEvalResult;
import de.prob.animator.domainobjects.EvaluationException;
import de.prob.animator.domainobjects.IEvalElement;
import de.prob.statespace.State;
import de.prob.statespace.Transition;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class TicTacToeRunner extends Runner {
    public TicTacToeRunner() {
        super("/TicTacToe/tictac.mch");
        this.initialise();
    }

    public void execSequence() throws Exception {
        int trainingEpisodes = 100;
        int gamesToPlay = 3;
        Agent agent = new QLearningAgent(new TicTacToeEnvironment(new TicTacToeRunner()));

        for (int game = 1; game <= gamesToPlay; game++) {
            System.out.println("\n=== Partie " + game + " ===");
            agent.train(trainingEpisodes);
            Environment env = new TicTacToeEnvironment(new TicTacToeRunner());
            env.reset();

            while (!isGameOver(env.getState())) {
                State s = env.getState();
                Transition a = agent.chooseAction(s);
                env.apply(a);
                prettyPrintTicTacToe(env.getState());
                System.out.println();
            }

            State finalState = env.getState();
            String win0 = finalState.eval("win(0)").toString();
            String win1 = finalState.eval("win(1)").toString();
            if (win0.equals("TRUE")) {
                System.out.println("Résultat: X gagne\n");
            } else if (win1.equals("TRUE")) {
                System.out.println("Résultat: O gagne\n");
            } else {
                System.out.println("Résultat: Match nul\n");
            }
        }

        playInteractiveGame(agent);
    }

    private void playInteractiveGame(Agent agent) throws Exception {
        System.out.println("\n=== Partie Interactive (Vous = X / Agent = O) ===");
        Environment env = new TicTacToeEnvironment(new TicTacToeRunner());
        env.reset();
        Scanner scanner = new Scanner(System.in);
    
        while (!isGameOver(env.getState())) {
            prettyPrintTicTacToe(env.getState());
            String turn = env.getState().eval("turn").toString();
    
            if (turn.equals("0")) {
                System.out.print("Entrez votre coup (ligne-colonne 1-3, ex: 2-2) : ");
                String line = scanner.nextLine();
                
                // Modification ici pour accepter les séparateurs '-' ou espaces
                String[] parts = line.trim().split("[^\\d]+"); // Split sur tout caractère non numérique
                //System.out.println("parts: " + parts[0] + " " + parts[1]);
                if (parts.length != 2) {
                    System.out.println("Format invalide. Exemple: 2-2 ou 1 3");
                    continue;
                }
    
                int row, col;
                try {
                    row = Integer.parseInt(parts[0]);
                    col = Integer.parseInt(parts[1]);
                    
                    // Validation des entrées
                    if (row < 1 || row > 3 || col < 1 || col > 3) {
                        System.out.println("Les valeurs doivent être entre 1 et 3.");
                        continue;
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("Ce ne sont pas des entiers valides.");
                    continue;
                }
    
                String opName = "place0";
                System.out.println("🔍 Actions disponibles :");
                for (Transition t : env.getActions()) {
                    System.out.println(" - " + t.getName() + " " + t.getParameterPredicate());
                }


                Transition move = findTransition(env, opName, row, col);
    
                if (move == null) {
                    System.out.println("Coup invalide. Réessayez.");
                    continue;
                }
                env.apply(move);
            } else {
                Transition aiMove = agent.chooseAction(env.getState());
                env.apply(aiMove);
                System.out.println("L'agent a joué.");
            }
        }
    

        prettyPrintTicTacToe(env.getState());
        State finalState = env.getState();
        String win0 = finalState.eval("win(0)").toString();
        String win1 = finalState.eval("win(1)").toString();
        if (win0.equals("TRUE")) {
            System.out.println("Résultat: Vous gagnez !");
        } else if (win1.equals("TRUE")) {
            System.out.println("Résultat: L'agent gagne !");
        } else {
            System.out.println("Résultat: Match nul !");
        }
    }   

            
    private Transition findTransition(Environment env, String opName, int row, int col) {
        List<Transition> actions = env.getActions(env.getState()); // ou env.getActions()
    
        for (Transition t : actions) {
            if (!t.getName().equals(opName)) continue;
            String paramPred = t.getParameterPredicate();
            //System.out.println("🔎 Test: " + paramPred);
    
            Matcher matcher = Pattern.compile(".*xx\\s*=\\s*(\\d+)\\s*&\\s*yy\\s*=\\s*(\\d+).*").matcher(paramPred);
            if (matcher.find()) {
                int r = Integer.parseInt(matcher.group(1));
                int c = Integer.parseInt(matcher.group(2));
                if (r == row && c == col) return t;
            }
        }
    
        System.out.println("❌ Aucune transition trouvée.");
        return null;
    }
    
        
    
    private boolean isGameOver(State s) throws EvaluationException {
        s.exploreIfNeeded();
        return s.eval("win(1)").toString().equals("TRUE") ||
               s.eval("win(0)").toString().equals("TRUE") ||
               s.getOutTransitions().isEmpty();
    }

    private void prettyPrintTicTacToe(State s) {
        try {
            String input = s.eval("square").toString();
            String[][] board = { {" ", " ", " "}, {" ", " ", " "}, {" ", " ", " "} };

            input = input.replaceAll("[{}\\s]", "");
            if (input.isEmpty()) {
                printBoard(board);
                return;
            }

            String[] entries = input.split(",");
            for (String entry : entries) {
                entry = entry.replaceAll("[()]", "");
                String[] parts = entry.split("↦");
                if (parts.length == 3) {
                    int row = Integer.parseInt(parts[0]) - 1;
                    int col = Integer.parseInt(parts[1]) - 1;
                    String value = parts[2].equals("0") ? "X" : "O";
                    board[row][col] = value;
                }
            }

            printBoard(board);
        } catch (Exception e) {
            System.out.println("Erreur d'affichage : " + e.getMessage());
        }
    }

    private void printBoard(String[][] board) {
        for (int i = 0; i < 3; i++) {
            System.out.println(" " + board[i][0] + " | " + board[i][1] + " | " + board[i][2]);
            if (i < 2) System.out.println("---+---+---");
        }
    }
}
