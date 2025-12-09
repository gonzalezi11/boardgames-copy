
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


public class Main extends Application {
    
    private Stage primaryStage;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showHomeScreen();
    }
    
    String game1 = "Battle Ship";
	String game2 = "Street Craps";
	String game3 = "Card Game";
    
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
     * Launches the Battleship game using the BattleShipView class.
     */
    private void startGame1() {
        System.out.println("Starting Game 1...");

        BattleshipGame.BattleshipFX bs = new BattleshipGame.BattleshipFX();
        Scene battleshipScene = bs.createScene(primaryStage, this::showHomeScreen);

        primaryStage.setTitle("Battle Ship");
        primaryStage.setScene(battleshipScene);
        System.out.println("Starting Game 1 (Battle Ship)...");

        // --- CORRECTED IMPLEMENTATION ---
        // Variable type must match the instantiated object type (BattleShipView)
        BattleShipView view = new BattleShipView(); 
        
        // NOTE: The createScene method must exist in BattleShipView with this signature:
        // public Scene createScene(Stage primaryStage, Runnable goHome) 
        Scene gameScene = view.createScene(primaryStage, this::showHomeScreen);
        
        primaryStage.setTitle(game1);
        primaryStage.setScene(gameScene);
        // ---------------------------------
    }

    private void startGame2() {
        System.out.println("Starting Game 2 (Street Craps)...");
        
        // 1. Create the DiceView instance
        DiceView view = new DiceView();
        
        // 2. Set the callback for the "Main Menu" button inside DiceView
        view.setGoHome(this::showHomeScreen);
        
        try {
            // 3. Launch the DiceView application on the main Stage.
            // This call will execute the DiceView's start(Stage) method, 
            // which creates and sets its own scene on the primaryStage.
            view.start(primaryStage);
            
        } catch (Exception e) {
            System.err.println("Failed to start DiceView:");
            e.printStackTrace();
            return; // Stop execution if the game fails to launch
        }
        
        // 4. Set the title (DiceView may overwrite it, but it's good practice)
        primaryStage.setTitle(game2);
        
        
    }

    
    private void startGame3() {
        System.out.println("Starting Game 3 (Blackjack)...");
        CardView view = new CardView();
        Scene cardScene = view.createScene(this::showHomeScreen);
        primaryStage.setTitle(game3);
        primaryStage.setScene(cardScene);
        System.out.println("Starting Game 3...");
        showGamePlaceholder(game3);
    }
    // Placeholder screen until you create your games
    private void showGamePlaceholder(String gameName) {
        Label label = new Label(gameName + " is loading...");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        Button backButton = new Button("Back to Home");
        styleButton(backButton, "#95a5a6");
        backButton.setOnAction(e -> showHomeScreen());
        
        VBox layout = new VBox(30);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.getChildren().addAll(label, backButton);
        
        Scene scene = new Scene(layout, 600, 500);
        primaryStage.setScene(scene);
        return;
    }
    // Helper method to style buttons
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
    
    public static void main(String[] args) {
        launch(args);
    }
}