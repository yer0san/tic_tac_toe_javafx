import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Random;

public class Main extends Application {

    Button[][] board = new Button[3][3];
    boolean xTurn = true;
    boolean singlePlayer = true;
    boolean gameOver = false;
    boolean paused = false;

    int totalGames = 0;
    int playerXWins = 0;
    int playerOWins = 0;
    int drawCount = 0;

    Label status = new Label("Player X Turn");
    Label score = new Label();

    Random random = new Random();

    @Override
    public void start(Stage stage) {

        choosePlayers();

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                Button btn = new Button("");
                btn.setPrefSize(100, 100);
                btn.setStyle("-fx-font-size: 28;");
                int r = i, c = j;

                btn.setOnAction(e -> handleMove(btn, r, c));

                board[i][j] = btn;
                grid.add(btn, j, i);
            }
        }

        updateScore();

        // --- CONTROL BUTTONS ---
        Button pauseBtn = new Button("Pause");
        Button changePlayersBtn = new Button("Change Players");
        Button quitBtn = new Button("Quit");

        pauseBtn.setOnAction(e -> togglePause(pauseBtn));
        changePlayersBtn.setOnAction(e -> changePlayers());
        quitBtn.setOnAction(e -> quitGame());

        HBox controls = new HBox(10, pauseBtn, changePlayersBtn, quitBtn);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, status, grid, controls, score);
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 420, 550);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Tic Tac Toe - JavaFX");
        stage.show();
    }

    void choosePlayers() {
        ChoiceDialog<Integer> dialog = new ChoiceDialog<>(1, 1, 2);
        dialog.setTitle("Players");
        dialog.setHeaderText("Number of Human Players");
        dialog.setContentText("Select:");

        int humans = dialog.showAndWait().orElse(1);
        singlePlayer = (humans == 1);
    }

    void handleMove(Button btn, int r, int c) {
        if (!btn.getText().isEmpty() || gameOver || paused) return;

        btn.setText(xTurn ? "X" : "O");
        btn.getStyleClass().add(xTurn ? "x-cell" : "o-cell");

        if (checkWin()) {
            gameOver = true;
            totalGames++;

            if (xTurn) playerXWins++;
            else playerOWins++;

            updateScore();
            endGame("Player " + (xTurn ? "X" : "O") + " Wins!");
            return;
        }

        if (boardFull()) {
            gameOver = true;
            totalGames++;
            drawCount++;

            updateScore();
            endGame("DRAW!");
            return;
        }

        xTurn = !xTurn;
        status.setText("Player " + (xTurn ? "X" : "O") + " Turn");

        if (singlePlayer && !xTurn) {
            computerMove();
        }
    }

    void computerMove() {
        if (gameOver || paused) return;

        if (tryMove("O")) return;
        if (tryMove("X")) return;

        while (true) {
            int r = random.nextInt(3);
            int c = random.nextInt(3);
            if (board[r][c].getText().isEmpty()) {
                handleMove(board[r][c], r, c);
                break;
            }
        }
    }

    boolean tryMove(String symbol) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j].getText().isEmpty()) {
                    board[i][j].setText(symbol);
                    boolean win = checkWin();
                    board[i][j].setText("");
                    if (win) {
                        handleMove(board[i][j], i, j);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    boolean checkWin() {
        for (int i = 0; i < 3; i++) {
            if (!board[i][0].getText().isEmpty() &&
                board[i][0].getText().equals(board[i][1].getText()) &&
                board[i][1].getText().equals(board[i][2].getText()))
                return true;

            if (!board[0][i].getText().isEmpty() &&
                board[0][i].getText().equals(board[1][i].getText()) &&
                board[1][i].getText().equals(board[2][i].getText()))
                return true;
        }

        if (!board[0][0].getText().isEmpty() &&
            board[0][0].getText().equals(board[1][1].getText()) &&
            board[1][1].getText().equals(board[2][2].getText()))
            return true;

        if (!board[0][2].getText().isEmpty() &&
            board[0][2].getText().equals(board[1][1].getText()) &&
            board[1][1].getText().equals(board[2][0].getText()))
            return true;

        return false;
    }

    boolean boardFull() {
        for (Button[] row : board)
            for (Button b : row)
                if (b.getText().isEmpty()) return false;
        return true;
    }

    void endGame(String message) {
        status.setText(message);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText(message);
        alert.setContentText("Play again?");

        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) resetBoard();
            else Platform.exit();
        });
    }

    void resetBoard() {
        for (Button[] row : board)
            for (Button b : row) {
                b.setText("");
                b.getStyleClass().removeAll("x-cell", "o-cell");
            }

        gameOver = false;
        paused = false;
        xTurn = true;
        status.setText("Player X Turn");
    }

    void updateScore() {
        score.setText(
                "Games: " + totalGames +
                " | X Wins: " + playerXWins +
                " | O Wins: " + playerOWins +
                " | Draws: " + drawCount
        );
    }

    void togglePause(Button pauseBtn) {
        paused = !paused;

        if (paused) {
            status.setText("Game Paused");
            pauseBtn.setText("Resume");
        } else {
            status.setText("Player " + (xTurn ? "X" : "O") + " Turn");
            pauseBtn.setText("Pause");
        }
    }

    void quitGame() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quit Game");
        alert.setHeaderText("Are you sure?");
        alert.setContentText("The game will be closed.");

        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) Platform.exit();
        });
    }

    void changePlayers() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Change Players");
        alert.setHeaderText("Change number of players?");
        alert.setContentText("Current game will be reset.");

        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                choosePlayers();
                resetBoard();
            }
        });
    }

    public static void main(String[] args) {
        launch();
    }
}
