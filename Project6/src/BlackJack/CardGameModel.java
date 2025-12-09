package BlackJack;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

// Multiplayer blackjack game - 2 players vs dealer
public class CardGameModel implements Serializable {
    
    private ArrayList<Integer> player1Cards;
    private ArrayList<Integer> player2Cards;
    private ArrayList<Integer> dealerCards;
    private boolean gameOver;
    private String winner;
    private int currentPlayer; // 1 or 2
    private boolean player1Done;
    private boolean player2Done;
    private Random random;
    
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
    
    // start new game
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
    
    // get a random card (1-13)
    private int getRandomCard() {
        int card = random.nextInt(13) + 1;
        if (card > 10) {
            return 10; // face cards
        }
        return card;
    }
    
    // current player takes a card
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
    
    // current player stands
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
    
    // dealer plays
    private void playDealer() {
        while (calculateTotal(dealerCards) < 17) {
            dealerCards.add(getRandomCard());
        }
        gameOver = true;
        findWinner();
    }
    
    // find winner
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
    
    public ArrayList<Integer> getPlayer1Cards() {
        return player1Cards;
    }
    
    public ArrayList<Integer> getPlayer2Cards() {
        return player2Cards;
    }
    
    public ArrayList<Integer> getDealerCards() {
        return dealerCards;
    }
    
    public int getPlayer1Value() {
        return calculateTotal(player1Cards);
    }
    
    public int getPlayer2Value() {
        return calculateTotal(player2Cards);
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
    
    public int getCurrentPlayer() {
        return currentPlayer;
    }
    
    public boolean isPlayer1Done() {
        return player1Done;
    }
    
    public boolean isPlayer2Done() {
        return player2Done;
    }
}
