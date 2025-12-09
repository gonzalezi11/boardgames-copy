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
import javafx.scene.control.ToggleButton;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.BattleShipGameState;

/**
 * View class for the Battleship game using JavaFX. Handles the UI components, and 
 * talks to the BattleShipGameState for game logic.
 */

public class BattleShipView {
	
	private boolean placingShips = false;
	private int[] shipLengths;
	private int shipIndex = 0;
	private boolean horizontal = true;

	private int placementPlayer = 0;
	private boolean[] playerPlaced = new boolean[] { false, false };

	/** Background music player for this screen. */
	private MediaPlayer bgm;
	
	 /** Holds the current game state. */
    private BattleShipGameState gameState;
    
    /**
     * Buttons representing the opponent's board and the player's own board.
     */
    private Button[][] opponentCells;
    private Button[][] ownCells;
    
    /**
     * labels for displaying game status and turn information.
     */
    private Label status;
    
    /** Label for displaying the current player's turn. */
    private Label turnLabel;
    
    /**
	 * Creates and returns the main scene for the Battleship game.
	 *
	 * @param primaryStage The primary stage of the application.
	 * @param goHome A Runnable to execute when returning to the home screen.
	 * @return The constructed Scene for the Battleship game.
	 */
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
        

        // Set background image
        root.setBackground(new Background(bgImage));
        
        // start background music
        startBgm();
        
        // Create buttons
        ToggleButton orientationBtn = new ToggleButton("Horizontal");
        Button newGameBtn = new Button("New Game");
        Button placeShipsBtn = new Button("Place Ships");
        Button saveBtn = new Button("Save Game");
        Button saveExitBtn = new Button("Save & Exit");
        Button exitBtn = new Button("Exit Without Saving");
        Button backBtn = new Button("Back");
        
        orientationBtn.setSelected(true);
        horizontal = true;
        
        // Checks to see if there is a saved game
        status = new Label(gameState.hasSave()
                ? "Loaded saved game."
                : "Ready. Start a new game when you want.");
        status.setFont(Font.font(14));

        turnLabel = new Label();
        turnLabel.setFont(Font.font(14));

        Label colors = new Label("Legend: Blue = Water | Gray = Ship | Red = Hit | White = Miss");

        colors.setFont(Font.font(13));

        HBox top = new HBox(12, newGameBtn, placeShipsBtn, orientationBtn, saveBtn, saveExitBtn, exitBtn, backBtn);

        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));
        root.setTop(top);
        
        newGameBtn.setOnAction(e -> {
            gameState.newGame();

            placementPlayer = 0;
            playerPlaced[0] = false;
            playerPlaced[1] = false;

            beginPlacementPhase();
            refreshBoards();
        });

        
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
                
                final int row = r;
                final int col = c;
                b.setOnAction(e -> handlePlaceShip(row, col));

  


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

        orientationBtn.setOnAction(e -> {
            horizontal = !horizontal;
            orientationBtn.setText(horizontal ? "Horizontal" : "Vertical");
        });

        saveBtn.setOnAction(e -> {
            gameState.save();
            status.setText("Saved.");
        });
        
        placeShipsBtn.setOnAction(e -> {
            placementPlayer = 0;
            playerPlaced[0] = false;
            playerPlaced[1] = false;

            beginPlacementPhase();
            refreshBoards();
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
        
        beginPlacementPhase();
        refreshBoards();
        return new Scene(root, 700, 850);
    }
    
    /** Stops the background music if it is playing. */
    private void stopBgm() {
        if (bgm != null) {
            bgm.stop();
            bgm.dispose();
            bgm = null;
        }
    }
    
    private void beginPlacementPhase() {
        BattleShipBoard board = gameState.getBoard(placementPlayer);

        board.clearBoard();
        shipLengths = board.getDefaultShipLengths(); 

        shipIndex = 0;
        placingShips = true;

        status.setText("Player " + (placementPlayer + 1) +
                ": place ship of length " + shipLengths[shipIndex] +
                " (" + (horizontal ? "Horizontal" : "Vertical") + ")");
    }


    private void handlePlaceShip(int row, int col) {
        if (!placingShips || shipLengths == null) return;

        BattleShipBoard board = gameState.getBoard(placementPlayer);
        int length = shipLengths[shipIndex];

        boolean placed = board.placeShip(row, col, length, horizontal);

        if (!placed) {
            status.setText("Invalid placement. Try again for length " + length + ".");
            refreshBoards();
            return;
        }

        shipIndex++;

        if (shipIndex >= shipLengths.length) {
            playerPlaced[placementPlayer] = true;

            // If Player 1 just finished, move to Player 2 placement
            if (placementPlayer == 0) {
                placementPlayer = 1;
                status.setText("Player 1 ships placed. Player 2, place your ships.");
                beginPlacementPhase();
                refreshBoards();
                return;
            }

            // Player 2 finished -> start shooting phase
            placingShips = false;
            status.setText("All ships placed! Player 1 to shoot.");
            refreshBoards();
            return;
        }

        status.setText("Player " + (placementPlayer + 1) +
                ": placed! Now place length " + shipLengths[shipIndex] +
                " (" + (horizontal ? "Horizontal" : "Vertical") + ")");

        refreshBoards();
    }


    /** Starts playing the background music in a loop. */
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

    /**
	 * Handles a shot fired at the specified row and column.
	 *
	 * @param row The row index of the shot.
	 * @param col The column index of the shot.
	 */
    private void handleShot(int row, int col) {
        int actingPlayer = gameState.getCurrentPlayer();
        BattleShipBoard.ShotResult result = gameState.fire(row, col);

        updateStatusAfterShot(result, actingPlayer);
        refreshBoards();
    }

    /**
     * Refreshes the display of both the opponent's and the player's own boards.
     */
    private void refreshBoards() {
    	int current = placingShips ? placementPlayer : gameState.getCurrentPlayer();

        int opponent = (current + 1) % 2;

        BattleShipBoard targetBoard = gameState.getBoard(opponent);
        BattleShipBoard myBoard = gameState.getBoard(current);

        if (gameState.isGameOver()) {
            turnLabel.setText("Game over");
        } else if (placingShips) {
            turnLabel.setText("Player " + (current + 1) + " placing ships");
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
                    button.setDisable(gameState.isGameOver() || placingShips);

                }
            }
        }

     // Your board: show ships + hits + misses with colors
        for (int r = 0; r < myBoard.getSize(); r++) {
            for (int c = 0; c < myBoard.getSize(); c++) {
                char cell = myBoard.getCell(r, c);
                Button button = ownCells[r][c];

                button.setText("");

                if (cell == 'H') {
                    // Hit = red
                    button.setStyle("-fx-background-color: #ff0000; -fx-border-color: #000000; -fx-border-width: 1;");
                } else if (cell == 'M') {
                    // Miss = white
                    button.setStyle("-fx-background-color: #ffffff; -fx-border-color: #000000; -fx-border-width: 1;");
                } else if (cell == 'S') {
                    // Ship = gray 
                    button.setStyle("-fx-background-color: #808080; -fx-border-color: #000000; -fx-border-width: 1;");
                } else {
                    // Water = blue
                    button.setStyle("-fx-background-color: #4aa3ff; -fx-border-color: #000000; -fx-border-width: 1;");
                }

                // Only clickable during placement
                button.setDisable(!placingShips);
            }
        }


        if (gameState.isGameOver() && gameState.getWinner() != null) {
            status.setText("Player " + (gameState.getWinner() + 1) + " wins!");
        }
    }

    /**
	 * Updates the status based on the the shotResult.
	 *
	 * @param result The result of the shot.
	 * @param actingPlayer The player who took the shot.
	 */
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
