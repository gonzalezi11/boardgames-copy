package view; // <-- Package changed to 'view'

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import BattleshipGame.BattleShipBoard; // <-- Imports the board logic

public class BattleShipView { // <-- Class name changed to BattleShipView

    private BattleShipBoard board;
    private Button[][] cells;
    private Label status;

    public Scene createScene(Stage primaryStage, Runnable goHome) {

        // NOTE: This assumes BattleShipBoard.java is successfully compiled and available.
        board = new BattleShipBoard(10);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        Button startBtn = new Button("Start Game");
        Button backBtn = new Button("Back");
        status = new Label("Press Start Game.");
        status.setFont(Font.font(14));

        HBox top = new HBox(12, startBtn, backBtn, status);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));
        root.setTop(top);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(2);
        gridPane.setVgap(2);
        gridPane.setAlignment(Pos.CENTER);
        
        // This visualizes the 10x10 Battleship grid
        int size = board.getSize(); 
        cells = new Button[size][size];

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Button b = new Button("");
                b.setPrefSize(45, 45);
                b.setFont(Font.font(14));
                b.setDisable(true); // Disable until game starts

                final int row = r;
                final int col = c;

                b.setOnAction(e -> handleShot(row, col));

                cells[r][c] = b;
                gridPane.add(b, c, r);
            }
        }

        root.setCenter(gridPane);

        startBtn.setOnAction(e -> {
            board.randomizeFleet();
            resetGrid();
            status.setText("Game start");
        });

        backBtn.setOnAction(e -> {
            goHome.run();
        });

        Scene scene = new Scene(root, 600, 650);
        return scene;
    }

    private void resetGrid() {
        int size = board.getSize();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                cells[r][c].setText("");
                cells[r][c].setDisable(false);
            }
        }
    }

    private void handleShot(int row, int col) {
        BattleShipBoard.ShotResult result = board.shoot(row, col);

        if (result == BattleShipBoard.ShotResult.HIT) {
            cells[row][col].setText("H");
            status.setText("Hit!");
            cells[row][col].setStyle("-fx-background-color: orange;");
        } else if (result == BattleShipBoard.ShotResult.SUNK) {
            cells[row][col].setText("H");
            status.setText("Sunk!");
            cells[row][col].setStyle("-fx-background-color: red;");
        } else if (result == BattleShipBoard.ShotResult.MISS) {
            cells[row][col].setText("M");
            status.setText("Miss.");
            cells[row][col].setStyle("-fx-background-color: lightblue;");
        } else {
            status.setText("Already tried.");
            return;
        }

        cells[row][col].setDisable(true);

        if (board.allSunk()) {
            status.setText("You win!");
            disableAll();
        }
    }

    private void disableAll() {
        int size = board.getSize();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                cells[r][c].setDisable(true);
            }
        }
    }
}