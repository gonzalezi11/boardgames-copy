package BlackJack;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.ArrayList;

/**
 * View class for the multiplayer Blackjack game with 2 players.
 * Handles the GUI display and user interactions.
 * @author Shri Karthikeyan
 */
public class CardView {
    
    /**
     * Controller that manages game logic and state.
     */
    private CardController controller;
    
    /**
     * Label displaying player 1's cards and total.
     */
    private Label player1Label;
    
    /**
     * Label displaying player 2's cards and total.
     */
    private Label player2Label;
    
    /**
     * Label displaying dealer's cards and total.
     */
    private Label dealerLabel;
    
    /**
     * Label showing game status and winner.
     */
    private Label statusLabel;
    
    /**
     * Label showing whose turn it is.
     */
    private Label turnLabel;
    
    /**
     * Button for taking another card.
     */
    private Button hitButton;
    
    /**
     * Button for ending current player's turn.
     */
    private Button standButton;
    
    /**
     * Creates and returns the game scene.
     * @param goHome callback to return to the main menu
     * @return the game scene
     */
    public Scene createScene(Runnable goHome) {
        
        controller = new CardController();
        
        Label title = new Label("BLACKJACK - 2 PLAYERS");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        turnLabel = new Label();
        turnLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        dealerLabel = new Label();
        dealerLabel.setStyle("-fx-font-size: 16px;");
        
        player1Label = new Label();
        player1Label.setStyle("-fx-font-size: 16px;");
        
        player2Label = new Label();
        player2Label.setStyle("-fx-font-size: 16px;");
        
        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        hitButton = new Button("Hit");
        hitButton.setPrefWidth(120);
        hitButton.setOnAction(e -> {
            controller.hit();
            updateScreen();
            controller.saveGame();
        });
        
        standButton = new Button("Stand");
        standButton.setPrefWidth(120);
        standButton.setOnAction(e -> {
            controller.stand();
            updateScreen();
            controller.saveGame();
        });
        
        Button newGameButton = new Button("New Game");
        newGameButton.setPrefWidth(120);
        newGameButton.setOnAction(e -> {
            controller.newGame();
            updateScreen();
        });
        
        Button backButton = new Button("Back");
        backButton.setPrefWidth(120);
        backButton.setOnAction(e -> {
            controller.saveGame();
            goHome.run();
        });
        
        HBox buttonRow = new HBox(10);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.getChildren().addAll(hitButton, standButton, newGameButton, backButton);
        
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 20; -fx-background-color: #2d5016;");
        root.getChildren().addAll(title, turnLabel, dealerLabel, player1Label, player2Label, 
                                   statusLabel, buttonRow);
        
        updateScreen();
        
        return new Scene(root, 600, 500);
    }
    
    /**
     * Updates all labels and buttons based on current game state.
     * Shows/hides dealer cards, updates turn indicator, and displays winner.
     */
    private void updateScreen() {
        CardGameModel model = controller.getModel();
        
        // Show dealer cards
        ArrayList<Integer> dealerCards = model.getDealerCards();
        if (!model.isGameOver()) {
            String dealerText = "Dealer: ";
            if (dealerCards.size() > 0) {
                dealerText = dealerText + dealerCards.get(0) + " ??";
            }
            dealerLabel.setText(dealerText);
        } else {
            String dealerText = "Dealer: ";
            for (int i = 0; i < dealerCards.size(); i++) {
                dealerText = dealerText + dealerCards.get(i) + " ";
            }
            dealerText = dealerText + "= " + model.getDealerValue();
            dealerLabel.setText(dealerText);
        }
        
        // Show player 1 cards
        ArrayList<Integer> player1Cards = model.getPlayer1Cards();
        String p1Text = "Player 1: ";
        for (int i = 0; i < player1Cards.size(); i++) {
            p1Text = p1Text + player1Cards.get(i) + " ";
        }
        p1Text = p1Text + "= " + model.getPlayer1Value();
        player1Label.setText(p1Text);
        
        // Show player 2 cards
        ArrayList<Integer> player2Cards = model.getPlayer2Cards();
        String p2Text = "Player 2: ";
        for (int i = 0; i < player2Cards.size(); i++) {
            p2Text = p2Text + player2Cards.get(i) + " ";
        }
        p2Text = p2Text + "= " + model.getPlayer2Value();
        player2Label.setText(p2Text);
        
        // Update turn indicator
        if (!model.isGameOver()) {
            if (model.getCurrentPlayer() == 1 && !model.isPlayer1Done()) {
                turnLabel.setText("→ Player 1's Turn");
                hitButton.setDisable(false);
                standButton.setDisable(false);
            } else if (model.getCurrentPlayer() == 2 && !model.isPlayer2Done()) {
                turnLabel.setText("→ Player 2's Turn");
                hitButton.setDisable(false);
                standButton.setDisable(false);
            } else {
                turnLabel.setText("Dealer's Turn...");
                hitButton.setDisable(true);
                standButton.setDisable(true);
            }
        } else {
            turnLabel.setText("");
            hitButton.setDisable(true);
            standButton.setDisable(true);
        }
        
        // Show status
        if (model.isGameOver()) {
            String win = model.getWinner();
            if (win.equals("player1")) {
                statusLabel.setText("PLAYER 1 WINS!");
            } else if (win.equals("player2")) {
                statusLabel.setText("PLAYER 2 WINS!");
            } else if (win.equals("dealer")) {
                statusLabel.setText("DEALER WINS");
            } else {
                statusLabel.setText("TIE GAME");
            }
        } else {
            statusLabel.setText("");
        }
    }
}
