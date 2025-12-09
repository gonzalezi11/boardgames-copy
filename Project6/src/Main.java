import BlackJack.CardView;
import StreetCraps.DiceView;
import view.BattleShipView;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Main file which runs all the code for this group project.
 * This class extends {@link javafx.application.Application} and serves as the entry point
 * for the JavaFX Game Collection application, providing a home screen to launch different games.
 * @author Eva Lesko
 */
public class Main extends Application {
    
    /**
     * The primary stage for this application, onto which the application scene is set.
     */
    private Stage primaryStage;
    
    /**
     * The main entry point for all JavaFX applications.
     * The start method is called after the init method has returned, and after the system is ready for the application to begin running.
     *
     * @param primaryStage the primary stage for this application, onto which the application scene can be set.
     * Applications may create other stages, if needed, but they will not be primary stages.
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showHomeScreen();
    }
    
    /**
     * The names of all three games:
     */
    String game1 = "Battle Ship";
	String game2 = "Street Craps";
	String game3 = "Card Game";
    
    /**
     * Configures and displays the home screen of the Game Collection application.
     * This screen contains buttons to launch each of the three available games.
     */
    private void showHomeScreen() {
    	
        // Create title label
        Label titleLabel = new Label("Game Collection");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        // Create subtitle
        Label subtitleLabel = new Label("Choose a game to play:");
        subtitleLabel.setFont(Font.font("Arial", 16));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");
        
        // Create game buttons
        Button game1Button = new Button(game1);
        styleButton(game1Button, "#3498db");
        game1Button.setOnAction(e -> startGame1());
        
        Button game2Button = new Button(game2);
        styleButton(game2Button, "#2ecc71");
        game2Button.setOnAction(e -> startGame2());
        
        Button game3Button = new Button(game3);
        styleButton(game3Button, "#e74c3c");
        game3Button.setOnAction(e -> startGame3());
        
        // Create layout
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.setStyle("-fx-background-color: #ecf0f1;");
        layout.getChildren().addAll(
            titleLabel, 
            subtitleLabel, 
            game1Button, 
            game2Button, 
            game3Button
        );
        
        // Create and set scene
        Scene scene = new Scene(layout, 600, 500);
        primaryStage.setTitle("Game Collection - Home");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    /**
     * Launches the Battleship game using the {@link view.BattleShipView} class.
     * It sets the game's scene on the primary stage and provides a callback to return to the home screen.
     */
    private void startGame1() {

        BattleShipView bs = new BattleShipView();
        Scene battleshipScene = bs.createScene(primaryStage, this::showHomeScreen);

        primaryStage.setTitle("Battle Ship");
        primaryStage.setScene(battleshipScene);

    }

    /**
     * Launches the Street Craps game using the {@link StreetCraps.DiceView} class.
     * It instantiates the view, sets the home screen callback, and calls the view's start method
     * to set the game's scene on the primary stage.
     */
    private void startGame2() {        
        // Create the DiceView instance
        DiceView view = new DiceView();
        
        // Set the callback for the "Main Menu" button inside DiceView
        view.setGoHome(this::showHomeScreen);
        
        try {
            // Launch the DiceView application on the main Stage.
            // This call will execute the DiceView's start(Stage) method, 
            // which creates and sets its own scene on the primaryStage.
            view.start(primaryStage);
            
        } catch (Exception e) {
            System.err.println("Failed to start DiceView:");
            e.printStackTrace();
            return; // Stop execution if the game fails to launch
        }
        
        // Set the title 
        primaryStage.setTitle(game2);
        
        
    }

    /**
     * Launches the Card Game (Blackjack) using the {@link BlackJack.CardView} class.
     * It creates the game's scene with a callback to return to the home screen and sets it on the primary stage.
     */
    private void startGame3() {
        CardView view = new CardView();
        
        // CardView's createScene takes a Runnable for the "Back" button
        Scene cardScene = view.createScene(this::showHomeScreen); 
        
        primaryStage.setTitle(game3);
        primaryStage.setScene(cardScene);
    }

    /**
     * Applies a specific visual style to a given JavaFX {@link javafx.scene.control.Button}.
     * This includes setting font, size, background color, text color, radius, and hover effects.
     *
     * @param button the {@link javafx.scene.control.Button} to be styled.
     * @param color the base hexadecimal color code (e.g., "#3498db") for the button's background.
     */
    private void styleButton(Button button, String color) {
        button.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        button.setPrefWidth(250);
        button.setPrefHeight(50);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );
        
        button.setOnMouseEntered(e -> 
            button.setStyle(
                "-fx-background-color: derive(" + color + ", -20%);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
            )
        );
        
        button.setOnMouseExited(e -> 
            button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;"
            )
        );
    }
    
    /**
     * The main method is ignored in correctly configured JavaFX applications.
     * The {@code launch} method is inherited from {@link javafx.application.Application} and is
     * the standard way to launch a JavaFX application.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}