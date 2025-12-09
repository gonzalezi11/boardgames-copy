```java
package BlackJack;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

/**
 * Model for a multiplayer Blackjack game with 2 players versus a dealer.
 * Handles game logic, card dealing, and determining winners.
 * @author Shri Karthikeyan
 */
public class CardGameModel implements Serializable {
    
    /**
     * Cards held by player 1.
     */
    private ArrayList<Integer> player1Cards;
    
    /**
     * Cards held by player 2.
     */
    private ArrayList<Integer> player2Cards;
    
    /**
     * Cards held by the dealer.
     */
    private ArrayList<Integer> dealerCards;
    
    /**
     * Whether the game has ended.
     */
    private boolean gameOver;
    
    /**
     * The winner of the game (player1, player2, dealer, or tie).
     */
    private String winner;
    
    /**
     * The current player's turn (1 or 2).
     */
    private int currentPlayer;
    
    /**
     * Whether player 1 has finished their turn.
     */
    private boolean player1Done;
    
    /**
     * Whether player 2 has finished their turn.
     */
    private boolean player2Done;
    
    /**
     * Random number generator for dealing cards.
     */
    private Random random;
    
    /**
     * Creates a new card game model with empty hands.
     */
    public CardGameModel() {
        player1Cards = new ArrayList<>();
        player2Cards = new ArrayList<>();
        dealerCards = new ArrayList<>();
        random = new Random();
        gameOver = false;
        winner = "";
        currentPlayer = 1;
        player1Done = false;
        player2Done = false;
    }
    
    /**
     * Starts a new game by clearing all hands and dealing 2 cards to each player.
     * Checks for immediate blackjack wins.
     */
    public void newGame() {
        player1Cards.clear();
        player2Cards.clear();
        dealerCards.clear();
        gameOver = false;
        winner = "";
        currentPlayer = 1;
        player1Done = false;
        player2Done = false;
        
        // deal 2 cards to each player
        player1Cards.add(getRandomCard());
        player1Cards.add(getRandomCard());
        player2Cards.add(getRandomCard());
        player2Cards.add(getRandomCard());
        dealerCards.add(getRandomCard());
        dealerCards.add(getRandomCard());
        
        // check for blackjack
        int p1Total = calculateTotal(player1Cards);
        int p2Total = calculateTotal(player2Cards);
        int dealerTotal = calculateTotal(dealerCards);
        
        if (dealerTotal == 21) {
            gameOver = true;
            winner = "dealer";
        } else if (p1Total == 21 && p2Total == 21) {
            gameOver = true;
            winner = "tie";
        } else if (p1Total == 21) {
            gameOver = true;
            winner = "player1";
        } else if (p2Total == 21) {
            gameOver = true;
            winner = "player2";
        }
    }
    
    /**
     * Gets a random card value between 1-13.
     * Face cards (J, Q, K) are worth 10.
     * @return a card value
     */
    private int getRandomCard() {
        int card = random.nextInt(13) + 1;
        if (card > 10) {
            return 10; // face cards
        }
        return card;
    }
    
    /**
     * Current player takes another card.
     * Checks for bust and switches turns if needed.
     */
    public void hit() {
        if (gameOver) {
            return;
        }
        
        if (currentPlayer == 1 && !player1Done) {
            player1Cards.add(getRandomCard());
            if (calculateTotal(player1Cards) > 21) {
                currentPlayer = 2;
                if (player2Done) {
                    playDealer();
                }
            }
        } else if (currentPlayer == 2 && !player2Done) {
            player2Cards.add(getRandomCard());
            if (calculateTotal(player2Cards) > 21) {
                playDealer();
            }
        }
    }
    
    /**
     * Current player ends their turn.
     * Switches to the other player or starts the dealer's turn.
     */
    public void stand() {
        if (gameOver) {
            return;
        }
        
        if (currentPlayer == 1) {
            player1Done = true;
            currentPlayer = 2;
            if (player2Done) {
                playDealer();
            }
        } else {
            player2Done = true;
            playDealer();
        }
    }
    
    /**
     * Dealer plays their hand so hits until 17 or higher
     * Ends the game and determines the winner.
     */
    private void playDealer() {
        while (calculateTotal(dealerCards) < 17) {
            dealerCards.add(getRandomCard());
        }
        gameOver = true;
        findWinner();
    }
    
    /**
     * Determines the winner by comparing all player totals.
     * Sets the winner variable to player1, player2, dealer, or tie.
     */
    private void findWinner() {
        int p1 = calculateTotal(player1Cards);
        int p2 = calculateTotal(player2Cards);
        int d = calculateTotal(dealerCards);
        
        boolean p1bust = p1 > 21;
        boolean p2bust = p2 > 21;
        boolean dbust = d > 21;
        
        if (p1bust && p2bust) {
            winner = "dealer";
            return;
        }
        
        if (dbust) {
            if (p1bust) {
                winner = "player2";
            } else if (p2bust) {
                winner = "player1";
            } else if (p1 > p2) {
                winner = "player1";
            } else if (p2 > p1) {
                winner = "player2";
            } else {
                winner = "tie";
            }
            return;
        }
        
        boolean p1wins = !p1bust && p1 > d;
        boolean p2wins = !p2bust && p2 > d;
        
        if (p1wins && p2wins) {
            if (p1 > p2) {
                winner = "player1";
            } else if (p2 > p1) {
                winner = "player2";
            } else {
                winner = "tie";
            }
        } else if (p1wins) {
            winner = "player1";
        } else if (p2wins) {
            winner = "player2";
        } else {
            winner = "dealer";
        }
    }
    
    /**
     * Calculates the total value of a hand of cards.
     * Aces are worth 11 unless that would cause a bust, then they're worth 1.
     * @param cards the hand to calculate
     * @return the total value
     */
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
    
    /**
     * Gets player 1's cards.
     * @return list of player 1's card values
     */
    public ArrayList<Integer> getPlayer1Cards() {
        return player1Cards;
    }
    
    /**
     * Gets player 2's cards.
     * @return list of player 2's card values
     */
    public ArrayList<Integer> getPlayer2Cards() {
        return player2Cards;
    }
    
    /**
     * Gets the dealer's cards.
     * @return list of dealer's card values
     */
    public ArrayList<Integer> getDealerCards() {
        return dealerCards;
    }
    
    /**
     * Gets player 1's hand total.
     * @return player 1's total value
     */
    public int getPlayer1Value() {
        return calculateTotal(player1Cards);
    }
    
    /**
     * Gets player 2's hand total.
     * @return player 2's total value
     */
    public int getPlayer2Value() {
        return calculateTotal(player2Cards);
    }
    
    /**
     * Gets the dealer's hand total.
     * @return dealer's total value
     */
    public int getDealerValue() {
        return calculateTotal(dealerCards);
    }
    
    /**
     * Checks if the game is over.
     * @return true if game has ended
     */
    public boolean isGameOver() {
        return gameOver;
    }
    
    /**
     * Gets the winner of the game.
     * @return winner (player1, player2, dealer, or tie)
     */
    public String getWinner() {
        return winner;
    }
    
    /**
     * Gets whose turn it is.
     * @return current player (1 or 2)
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }
    
    /**
     * Checks if player 1 has finished their turn.
     * @return true if player 1 is done
     */
    public boolean isPlayer1Done() {
        return player1Done;
    }
    
    /**
     * Checks if player 2 has finished their turn.
     * @return true if player 2 is done
     */
    public boolean isPlayer2Done() {
        return player2Done;
    }
}
```
