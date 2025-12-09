ppackage StreetCraps;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * DiceView class implements the GUI for the Street Craps game. It displays dice
 * characters, shows game phase, tracks the current players turns, and displays
 * scores. Also includes buttons for rolling dice, switching players, new match
 * and returning to main menu. It handles the games, updates the display, and
 * detects when a match is over and saves the progress.
 * 
 * @author Ignacio Gonzalez
 */

public class DiceView extends Application {

	private DiceController gameController;

	private Label die1Label;
	private Label die2Label;
	private Label sumLabel;

	// status labels
	private Label phaseLabel;
	private Label pointLabel;
	private TextArea statusArea;

	// multiplayer labels
	private Label currentPlayerLabel;
	private Label scoreLabel;

	// buttons
	private Button rollButton;
	private Button newGameButton;
	private Button menuButton;
	private Button nextPlayerButton;

	private Runnable goHome;

	// dice characters
	private static final String[] DICE_FACES = { "⚀", "⚁", "⚂", "⚃", "⚄", "⚅" };

	@Override
	public void start(Stage stage) throws Exception {
		gameController = new DiceController();
		BorderPane root = new BorderPane();
		initializeComponents();

		VBox centerContent = buildCenter();
		root.setCenter(centerContent);

		setupEventHandlers();
		updateMultiplayerDisplay();

		Scene scene = new Scene(root, 600, 650); 
		stage.setScene(scene);
		stage.setTitle("Street Craps - 2 Players");

		stage.setOnCloseRequest(event -> {
			try {
				gameController.saveGame();
			} catch (IOException e) {
				e.printStackTrace();
			}
		});

		stage.show();
	}

	public void setGoHome(Runnable goHome) {
		this.goHome = goHome;
	}

	// author : eva lesko
	private void styleButton(Button button, String color) {
		button.setFont(Font.font("Arial", FontWeight.BOLD, 16));
		button.setPrefWidth(250);
		button.setPrefHeight(50);

		String defaultStyle = "-fx-background-color: " + color + ";" + "-fx-text-fill: white;"
				+ "-fx-background-radius: 15;" + "-fx-cursor: hand;"
				+ "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0.5, 0.0, 0.0);";

		String hoverStyle = "-fx-background-color: derive(" + color + ", -10%);" + "-fx-text-fill: white;"
				+ "-fx-background-radius: 15;" + "-fx-cursor: hand;"
				+ "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 15, 0.5, 0.0, 0.0);";

		button.setStyle(defaultStyle);

		button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
		button.setOnMouseExited(e -> button.setStyle(defaultStyle));
	}

	private void initializeComponents() {
		// dice labels
		die1Label = new Label(DICE_FACES[0]);
		die1Label.setFont(Font.font("Arial", 150));

		die2Label = new Label(DICE_FACES[0]);
		die2Label.setFont(Font.font("Arial", 150));

		// sum label
		sumLabel = new Label("Sum: -");
		sumLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));

		// phase label
		phaseLabel = new Label("Come-Out Roll");
		phaseLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
		phaseLabel.setTextFill(Color.rgb(0, 100, 200));

		// point label
		pointLabel = new Label("");
		pointLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
		pointLabel.setTextFill(Color.rgb(200, 0, 0));

		// mulltiplayer labels
		currentPlayerLabel = new Label("Player 1's Turn");
		currentPlayerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
		currentPlayerLabel.setTextFill(Color.rgb(50, 50, 200));

		scoreLabel = new Label("Player 1: 0  |  Player 2: 0");
		scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

		// status area
		statusArea = new TextArea("Click ROLL DICE to begin!");
		statusArea.setFont(Font.font("Arial", FontWeight.BOLD, 24));
		statusArea.setEditable(false);
		statusArea.setWrapText(true);
		statusArea.setPrefHeight(300);
		statusArea.setMaxWidth(550);

		rollButton = new Button("ROLL DICE");
		styleButton(rollButton, "#2ecc71");
		rollButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
		rollButton.setPrefSize(250, 60);

		newGameButton = new Button("NEW GAME");
		styleButton(newGameButton, "#3498db");
		newGameButton.setDisable(true);

		nextPlayerButton = new Button("NEXT PLAYER");
		styleButton(nextPlayerButton, "#e67e22");
		nextPlayerButton.setDisable(true);

		menuButton = new Button("MAIN MENU");
		styleButton(menuButton, "#95a5a6");
		menuButton.setPrefSize(250, 60);
	}

	private VBox buildCenter() {
		VBox centerBox = new VBox(15);
		centerBox.setAlignment(Pos.CENTER);

		// multiplayer info
		VBox multiplayerBox = new VBox(5);
		multiplayerBox.setAlignment(Pos.CENTER);
		multiplayerBox.getChildren().addAll(currentPlayerLabel, scoreLabel);

		// phase and point info
		VBox infoBox = new VBox(5);
		infoBox.setAlignment(Pos.CENTER);
		infoBox.getChildren().addAll(phaseLabel, pointLabel);

		// dice display
		HBox diceBox = new HBox(50);
		diceBox.setAlignment(Pos.CENTER);
		diceBox.getChildren().addAll(die1Label, die2Label);

		// sum display
		HBox sumBox = new HBox();
		sumBox.setAlignment(Pos.CENTER);
		sumBox.getChildren().add(sumLabel);

		// status area
		HBox statusBox = new HBox();
		statusBox.setAlignment(Pos.CENTER);
		statusBox.getChildren().add(statusArea);

		// buttons
		VBox buttonBox = new VBox(5);
		buttonBox.setAlignment(Pos.CENTER);
		buttonBox.getChildren().addAll(rollButton, nextPlayerButton, newGameButton, menuButton);

		centerBox.getChildren().addAll(multiplayerBox, infoBox, diceBox, sumBox, statusBox, buttonBox);

		return centerBox;
	}

	private void setupEventHandlers() {
		rollButton.setOnAction(e -> handleRoll());
		newGameButton.setOnAction(e -> handleNewGame());
		menuButton.setOnAction(e -> handleMenu());
		nextPlayerButton.setOnAction(e -> handleNextPlayer());
	}

	private void handleRoll() {
		int result = gameController.roll();
		updateDiceDisplay();
		updatePhaseDisplay();
		// updateMultiplayerDisplay();
		processResult(result);
	}

	private void updateDiceDisplay() {
		int die1 = gameController.getDie1();
		int die2 = gameController.getDie2();

		die1Label.setText(DICE_FACES[die1 - 1]);
		die2Label.setText(DICE_FACES[die2 - 1]);
		sumLabel.setText("Sum: " + gameController.getSum());
	}

	private void updatePhaseDisplay() {
		try {
			if (gameController.getCurrentPhase() == DiceModel.COME_OUT) {
				phaseLabel.setText("Come-Out Roll");
				pointLabel.setText("");
			} else {
				phaseLabel.setText("Point Phase");
				Integer point = gameController.getPoint();
				pointLabel.setText("Point: " + point);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void updateMultiplayerDisplay() {
		int currentPlayer = gameController.getCurrentPlayer();
		currentPlayerLabel.setText("Player " + currentPlayer + "'s Turn");

		int p1Wins = gameController.getPlayer1Wins();
		int p2Wins = gameController.getPlayer2Wins();
		scoreLabel.setText("Player 1: " + p1Wins + "  |  Player 2: " + p2Wins);
	}

	private void processResult(int result) {
		int sum = gameController.getSum();
		int phase = gameController.getCurrentPhase();

		if (result == DiceModel.RESULT_WIN) {
			handleWin(sum, phase);
		} else if (result == DiceModel.RESULT_LOSE) {
			handleLoss(sum, phase);
		} else if (result == DiceModel.RESULT_CONTINUE) {
			handleContinue(sum, phase);
		}
	}

	private void handleWin(int sum, int phase) {
		String message = "";
		if (phase == DiceModel.COME_OUT) {
			message = "You rolled " + sum + " - YOU WIN!\n";
		} else {
			message = "You rolled your point " + sum + " before rolling a 7!";
		}

		message += "\n\nPlayer " + gameController.getCurrentPlayer() + " wins this round!";
		statusArea.setText(message);
		updateMultiplayerDisplay();

		rollButton.setDisable(true);

		// check if match is over
		if (gameController.isMatchOver()) {
			handleMatchOver();
		} else {
			nextPlayerButton.setDisable(false);
			nextPlayerButton.setVisible(true);
		}
	}

	private void handleLoss(int sum, int phase) {
		String message = "";
		if (phase == DiceModel.COME_OUT) {
			message = "Craps Out - You Lose!\n" + "You rolled a " + sum + " on the come out roll.";
		} else {
			message = "YOU LOSE!\n" + "You rolled a 7 before making the point " + gameController.getPoint() + ".";
		}

		message += "\n\nPlayer " + gameController.getCurrentPlayer() + " loses this round.";
		statusArea.setText(message);
		updateMultiplayerDisplay();

		rollButton.setDisable(true);
		nextPlayerButton.setDisable(false);

	}

	private void handleContinue(int sum, int phase) {
		if (phase == DiceModel.POINT) {
			Integer point = gameController.getPoint();
			statusArea.setText(
					"Rolled " + sum + "\n" + "Point is " + point + " Roll " + point + " to WIN " + "Roll 7 to LOSE");
		} else {
			Integer point = gameController.getPoint();
			statusArea.setText("Point: " + point + " Roll " + point + " to WIN" + " Roll 7 to LOSE");
		}
	}

	private void handleNextPlayer() {
		gameController.switchPlayer();
		updateMultiplayerDisplay();

		die1Label.setText(DICE_FACES[0]);
		die2Label.setText(DICE_FACES[0]);
		sumLabel.setText("Sum: -");
		phaseLabel.setText("Come-Out Roll");
		pointLabel.setText("");
		statusArea.setText("Player " + gameController.getCurrentPlayer() + "'s turn! Click ROLL DICE to begin!");

		rollButton.setDisable(false);
		nextPlayerButton.setDisable(true);

	}

	private void handleMatchOver() {
		int winner = gameController.getMatchWinner();

		statusArea.setText("🏆 PLAYER " + winner + " WINS THE MATCH! 🏆\n" + "Final Scores:\n" + "Player 1: "
				+ gameController.getPlayer1Wins() + "\n" + "Player 2: " + gameController.getPlayer2Wins());

		rollButton.setDisable(true);
		nextPlayerButton.setDisable(true);
		newGameButton.setDisable(false);
		newGameButton.setText("NEW MATCH");
	}

	private void handleNewGame() {
		gameController.newMatch();
		newGameButton.setText("NEW GAME");

		die1Label.setText(DICE_FACES[0]);
		die2Label.setText(DICE_FACES[0]);
		sumLabel.setText("Sum: -");
		phaseLabel.setText("Come-Out Roll");
		pointLabel.setText("");
		statusArea.setText("Roll dice to begin!");

		updateMultiplayerDisplay();
		rollButton.setDisable(false);
		newGameButton.setDisable(true);
		nextPlayerButton.setDisable(true);
	}

	private void handleMenu() {
		try {
			gameController.saveGame();
		} catch (IOException e) {
			e.printStackTrace();
		}
		if (goHome != null) {
			goHome.run();
		} else {
			System.exit(0);
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}
