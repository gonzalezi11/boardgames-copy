/**
 * Model class for a simple Dice Game.
 * Tracks player scores and game state.
 */
public class DiceGameModel {
    
    private int player1Score;
    private int player2Score;
    private int currentPlayer;
    
    /**
     * Constructor - initializes a new dice game.
     */
    public DiceGameModel() {
        this.player1Score = 0;
        this.player2Score = 0;
        this.currentPlayer = 1;
    }
    
    /**
     * Gets the current player number.
     * @return 1 or 2
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }
    
    /**
     * Switches to the next player.
     */
    public void switchPlayer() {
        if (currentPlayer == 1) {
            currentPlayer = 2;
        } else {
            currentPlayer = 1;
        }
    }
    
    /**
     * Gets player 1's score.
     * @return player 1 score
     */
    public int getPlayer1Score() {
        return player1Score;
    }
    
    /**
     * Gets player 2's score.
     * @return player 2 score
     */
    public int getPlayer2Score() {
        return player2Score;
    }
    
    /**
     * Adds points to player 1's score.
     * @param points points to add
     */
    public void addToPlayer1Score(int points) {
        player1Score += points;
    }
    
    /**
     * Adds points to player 2's score.
     * @param points points to add
     */
    public void addToPlayer2Score(int points) {
        player2Score += points;
    }
}
