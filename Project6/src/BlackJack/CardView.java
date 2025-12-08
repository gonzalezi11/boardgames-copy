package BlackJack;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.ArrayList;

// blackjack GUI
public class CardView {
    
    private CardController controller;
    private Label dealerLabel;
    private Label playerLabel;
    private Label statusLabel;
    private Button hitButton;
    private Button standButton;
    
    public Scene createScene(Runnable goHome) {
        
        controller = new CardController();
        
        Label title = new Label("BLACKJACK");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        dealerLabel = new Label();
        dealerLabel.setStyle("-fx-font-size: 16px;");
        
        playerLabel = new Label();
        playerLabel.setStyle("-fx-font-size: 16px;");
        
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
        
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 20;");
        root.getChildren().addAll(title, dealerLabel, playerLabel, statusLabel, 
                                   hitButton, standButton, newGameButton, backButton);
        
        updateScreen();
        
        return new Scene(root, 500, 450);
    }
    
    private void updateScreen() {
        CardGameModel model = controller.getModel();
        
        // show player cards
        ArrayList<Integer> playerCards = model.getPlayerCards();
        String playerText = "You: ";
        for (int i = 0; i < playerCards.size(); i++) {
            playerText = playerText + playerCards.get(i) + " ";
        }
        playerText = playerText + "= " + model.getPlayerValue();
        playerLabel.setText(playerText);
        
        // show dealer cards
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
        
        // show status
        if (model.isGameOver()) {
            hitButton.setDisable(true);
            standButton.setDisable(true);
            
            if (model.getWinner().equals("player")) {
                statusLabel.setText("YOU WIN!");
            } else if (model.getWinner().equals("dealer")) {
                statusLabel.setText("Dealer Wins");
            } else {
                statusLabel.setText("TIE");
            }
        } else {
            hitButton.setDisable(false);
            standButton.setDisable(false);
            statusLabel.setText("Your turn");
        }
    }
}