package BlackJack;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

// blackjack game
public class CardGameModel implements Serializable {
    
    private ArrayList<Integer> playerCards;
    private ArrayList<Integer> dealerCards;
    private boolean gameOver;
    private String winner;
    private Random random;
    
    public CardGameModel() {
        playerCards = new ArrayList<>();
        dealerCards = new ArrayList<>();
        random = new Random();
        gameOver = false;
        winner = "";
    }
    
    // start new game
    public void newGame() {
        playerCards.clear();
        dealerCards.clear();
        gameOver = false;
        winner = "";
        
        // deal 2 cards to player
        playerCards.add(getRandomCard());
        playerCards.add(getRandomCard());
        
        // deal 2 cards to dealer
        dealerCards.add(getRandomCard());
        dealerCards.add(getRandomCard());
        
        // check for blackjack
        int playerTotal = calculateTotal(playerCards);
        int dealerTotal = calculateTotal(dealerCards);
        
        if (playerTotal == 21 && dealerTotal == 21) {
            gameOver = true;
            winner = "tie";
        } else if (playerTotal == 21) {
            gameOver = true;
            winner = "player";
        } else if (dealerTotal == 21) {
            gameOver = true;
            winner = "dealer";
        }
    }
    
    // get a random card (1-11)
    private int getRandomCard() {
        int card = random.nextInt(13) + 1;
        if (card > 10) {
            return 10; // face cards
        }
        return card;
    }
    
    // player takes a card
    public void hit() {
        if (gameOver) {
            return;
        }
        
        playerCards.add(getRandomCard());
        
        if (calculateTotal(playerCards) > 21) {
            gameOver = true;
            winner = "dealer";
        }
    }
    
    // player stops
    public void stand() {
        if (gameOver) {
            return;
        }
        
        // dealer hits until 17
        while (calculateTotal(dealerCards) < 17) {
            dealerCards.add(getRandomCard());
        }
        
        gameOver = true;
        
        int playerTotal = calculateTotal(playerCards);
        int dealerTotal = calculateTotal(dealerCards);
        
        if (dealerTotal > 21) {
            winner = "player";
        } else if (playerTotal > dealerTotal) {
            winner = "player";
        } else if (playerTotal < dealerTotal) {
            winner = "dealer";
        } else {
            winner = "tie";
        }
    }
    
    // add up card values
    private int calculateTotal(ArrayList<Integer> cards) {
        int total = 0;
        int aces = 0;
        
        for (int i = 0; i < cards.size(); i++) {
            int card = cards.get(i);
            
            if (card == 1) {
                total = total + 11;
                aces = aces + 1;
            } else {
                total = total + card;
            }
        }
        
        // if over 21, make aces worth 1
        while (total > 21 && aces > 0) {
            total = total - 10;
            aces = aces - 1;
        }
        
        return total;
    }
    
    public ArrayList<Integer> getPlayerCards() {
        return playerCards;
    }
    
    public ArrayList<Integer> getDealerCards() {
        return dealerCards;
    }
    
    public int getPlayerValue() {
        return calculateTotal(playerCards);
    }
    
    public int getDealerValue() {
        return calculateTotal(dealerCards);
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public String getWinner() {
        return winner;
    }
}