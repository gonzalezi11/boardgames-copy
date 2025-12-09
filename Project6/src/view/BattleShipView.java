package view;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.util.Objects;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.BattleShipGameState;

public class BattleShipView {
	private MediaPlayer bgm;
    private BattleShipGameState gameState;
    private Button[][] opponentCells;
    private Button[][] ownCells;
    private Label status;
    private Label turnLabel;

    public Scene createScene(Stage primaryStage, Runnable goHome) {

        gameState = BattleShipGameState.load();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));
        
        Image bg = new Image(getClass().getResource("/download.jpg").toExternalForm());

        BackgroundSize bgsize = new BackgroundSize(
                100, 100, true, true, true, false
        );

        BackgroundImage bgImage = new BackgroundImage(
                bg,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                bgsize
        );

        root.setBackground(new Background(bgImage));
        startBgm();
        Button newGameBtn = new Button("New Game");
        Button saveBtn = new Button("Save Game");
        Button saveExitBtn = new Button("Save & Exit");
        Button exitBtn = new Button("Exit Without Saving");
        Button backBtn = new Button("Back");

        status = new Label(gameState.hasSave()
                ? "Loaded saved game."
                : "Ready. Start a new game when you want.");
        status.setFont(Font.font(14));

        turnLabel = new Label();
        turnLabel.setFont(Font.font(14));

        Label colors = new Label("Legend: Blue = Water | Red = Hit | White = Miss");
        colors.setFont(Font.font(13));

        HBox top = new HBox(12, newGameBtn, saveBtn, saveExitBtn, exitBtn, backBtn);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));
        root.setTop(top);

        int size = gameState.getBoard(0).getSize();
        opponentCells = new Button[size][size];
        ownCells = new Button[size][size];

        GridPane opponentGrid = new GridPane();
        opponentGrid.setHgap(2);
        opponentGrid.setVgap(2);
        opponentGrid.setAlignment(Pos.CENTER);

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Button b = new Button("");
                b.setPrefSize(40, 40);
                b.setFont(Font.font(14));

                // Water default blue
                b.setStyle("-fx-background-color: #4aa3ff; -fx-border-color: #000000; -fx-border-width: 1;");

                final int row = r;
                final int col = c;
                b.setOnAction(e -> handleShot(row, col));

                opponentCells[r][c] = b;
                opponentGrid.add(b, c, r);
            }
        }

        GridPane ownGrid = new GridPane();
        ownGrid.setHgap(2);
        ownGrid.setVgap(2);
        ownGrid.setAlignment(Pos.CENTER);

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Button b = new Button("");
                b.setPrefSize(40, 40);
                b.setFont(Font.font(14));

                // Water default blue
                b.setStyle("-fx-background-color: #4aa3ff; -fx-border-color: #000000; -fx-border-width: 1;");

                b.setDisable(true);

                ownCells[r][c] = b;
                ownGrid.add(b, c, r);
            }
        }

        VBox center = new VBox(12, turnLabel, colors, new Label("Opponent Board"), opponentGrid,
new Label("Your Board"), ownGrid,status);

        center.setAlignment(Pos.CENTER);
        root.setCenter(center);
        // Styles the center with glassy look, got this from https://docs.oracle.com/javafx/2/architecture/jfxpub-architecture.htm
        center.setStyle(
        	    "-fx-background-color: rgba(0, 0, 0, 0.18);" +
        	    "-fx-background-radius: 14;" +
        	    "-fx-padding: 16;"
        	);


        newGameBtn.setOnAction(e -> {
            gameState.newGame();
            status.setText("Player 1 starts.");
            refreshBoards();
        });

        saveBtn.setOnAction(e -> {
            gameState.save();
            status.setText("Saved.");
        });

        saveExitBtn.setOnAction(e -> {
            gameState.save();
            goHome.run();
        });

        exitBtn.setOnAction(e -> {
            gameState.deleteSave();
            goHome.run();
        });

        backBtn.setOnAction(e -> {
            stopBgm();
            goHome.run();
        });

        refreshBoards();

        return new Scene(root, 700, 850);
    }
    
    private void stopBgm() {
        if (bgm != null) {
            bgm.stop();
            bgm.dispose();
            bgm = null;
        }
    }

    private void startBgm() {
        if (bgm != null) return;

        var url = getClass().getResource("/one-piece_opening-1-we-are.mp3");
        if (url == null) {
            System.out.println("Music file not found.");
            return;
        }

        Media media = new Media(url.toExternalForm());
        bgm = new MediaPlayer(media);
        bgm.setCycleCount(MediaPlayer.INDEFINITE);
        bgm.setVolume(0.25);
        bgm.play();
    }

    private void handleShot(int row, int col) {
        int actingPlayer = gameState.getCurrentPlayer();
        BattleShipBoard.ShotResult result = gameState.fire(row, col);

        updateStatusAfterShot(result, actingPlayer);
        refreshBoards();
    }

    private void refreshBoards() {
        int current = gameState.getCurrentPlayer();
        int opponent = (current + 1) % 2;

        BattleShipBoard targetBoard = gameState.getBoard(opponent);
        BattleShipBoard myBoard = gameState.getBoard(current);

        if (gameState.isGameOver()) {
            turnLabel.setText("Game over");
        } else {
            turnLabel.setText("Player " + (current + 1) + " to shoot");
        }

        // Opponent board: hide ships, show only hits/misses with legend colors
        for (int r = 0; r < targetBoard.getSize(); r++) {
            for (int c = 0; c < targetBoard.getSize(); c++) {
                char cell = targetBoard.getCell(r, c);
                Button button = opponentCells[r][c];

                if (cell == 'H') {
                    button.setText("");
                    button.setStyle("-fx-background-color: #ff0000; -fx-border-color: #000000; -fx-border-width: 1;");
                    button.setDisable(true);
                } else if (cell == 'M') {
                    button.setText("");
                    button.setStyle("-fx-background-color: #ffffff; -fx-border-color: #000000; -fx-border-width: 1;");
                    button.setDisable(true);
                } else {
                    button.setText("");
                    button.setStyle("-fx-background-color: #4aa3ff; -fx-border-color: #000000; -fx-border-width: 1;");
                    button.setDisable(gameState.isGameOver());
                }
            }
        }

        // Your board: show characters (you can color these too if you want)
        for (int r = 0; r < myBoard.getSize(); r++) {
            for (int c = 0; c < myBoard.getSize(); c++) {
                char cell = myBoard.getCell(r, c);
                Button button = ownCells[r][c];

                if (cell == 'H') {
                    button.setText("H");
                } else if (cell == 'M') {
                    button.setText("M");
                } else if (cell == 'S') {
                    button.setText("S");
                } else {
                    button.setText("");
                }
            }
        }

        if (gameState.isGameOver() && gameState.getWinner() != null) {
            status.setText("Player " + (gameState.getWinner() + 1) + " wins!");
        }
    }

    private void updateStatusAfterShot(BattleShipBoard.ShotResult result, int actingPlayer) {
        int nextPlayer = gameState.getCurrentPlayer();

        switch (result) {
            case HIT:
                status.setText("Hit! Next: Player " + (nextPlayer + 1));
                break;
            case SUNK:
                status.setText("Sunk! Next: Player " + (nextPlayer + 1));
                break;
            case MISS:
                status.setText("Miss. Next: Player " + (nextPlayer + 1));
                break;
            case ALREADY_TRIED:
                status.setText("Already tried. Player " + (actingPlayer + 1) + ", pick a new spot.");
                break;
            default:
                status.setText("");
        }
    }
}
