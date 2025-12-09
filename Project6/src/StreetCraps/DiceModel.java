package StreetCraps;

import java.io.Serializable;

/**
 * DiceModel class for implementing the game logic for Street Craps.
 * It manages 2 part game play of come out roll and point phase. The
 * class tracks dice values, game state, current player, win counts, and progress.
 * It also implements methods for rolling, switching players, and starting a new game/match.
 * 
 * 
 * @author Ignacio Gonzalez
 */

@SuppressWarnings("serial")
public class DiceModel implements Serializable{

	public final static int COME_OUT = 0;
	public final static int POINT = 1;
	public final static int RESULT_WIN = 1;
	public final static int RESULT_LOSE = 2;
	public final static int RESULT_CONTINUE = 0;

	private Dice die1;
	private Dice die2;
	private int curPhase;
	private Integer point;
	private boolean gameOver;
	private int result;
	
	private int currentPlayer;
	private int player1Win;
	private int player2Win;
	private int roundsLeft;

	public DiceModel() {
		die1 = new Dice();
		die2 = new Dice();
		curPhase = COME_OUT;
		point = null;
		gameOver = false;
		result = RESULT_CONTINUE;
		
		currentPlayer = 1;
        player1Win = 0;
        player2Win = 0; 
        roundsLeft = 3; 
	}
	
	public int roll() {
		 die1.roll();
		 die2.roll();
		 
		 int sum = die1.getValue() + die2.getValue();
		 
		 if (curPhase == COME_OUT) {
			 return comeOutRoll(sum);
		 } else {
			 return pointRoll(sum);
		 }
	}
 
	private int comeOutRoll(int sum) {
		// 7/11 = immediate win
		if (sum == 7 || sum == 11) {
			gameOver = true;
			result = RESULT_WIN;
			win();
			return result;
		}
		
		// 2,3,12  = lose
		if (sum == 2 || sum == 3 || sum == 12) {
			gameOver = true;
			result = RESULT_LOSE;
			return result;
		}
		
		point = sum;
		curPhase = POINT;
		result = RESULT_CONTINUE;
		return result;
	}
	
	private int pointRoll(int sum) {
		// roll point = lose
		if (sum == point) {
			gameOver = true;
			result = RESULT_WIN;
			win();
			return result;
		}
		// 7 = lose
		if (sum == 7) {
			gameOver = true;
			result = RESULT_LOSE;
			return result;
		}
		
		// anything else rolled, keep rolling
		result = RESULT_CONTINUE;
		return result;
		
	}
	
	private void win() {
		if (currentPlayer == 1) {
			player1Win ++;
		} else {
			player2Win ++;
		}
	}
	
	public void switchPlayer() {
	    if (currentPlayer == 1) {
	        currentPlayer = 2;
	    } else {
	        currentPlayer = 1;
	    }
	    newGame(); 
	}
	
	public void newGame() {
		curPhase = COME_OUT;
        point = null;
        gameOver = false;
        result = RESULT_CONTINUE;
        die1.setValue(1);
        die2.setValue(1);
	}
	
	public void newMatch() {
        newGame();
        currentPlayer = 1;
        player1Win = 0;
        player2Win = 0;
    }
	
	public boolean isMatchOver() {
        return player1Win >= roundsLeft || player2Win >= roundsLeft;
    }
	
	public int getWinner() {
		if (player1Win >= roundsLeft) {
			return 1;
		}
		
		if (player2Win >= roundsLeft) {
			return 2;
		}
		return 0;
	}
	
	
	
	public int getDie1Value() {
		return die1.getValue();
	}
	
	public int getDie2Value() {
		return die2.getValue();
	}
	
	public int getSum() {
		return die1.getValue() + die2.getValue();
	}
	
	public int getCurrentPhase() {
		return curPhase;
	}
	
	public Integer getPoint() {
		return point;
	}
	
	public boolean isGameOver() {
		return gameOver;
	}
	
	public int getResult() {
		return result;
	}
	
	public int getCurrentPlayer() {
        return currentPlayer;
    }
    
    public int getPlayer1Wins() {
        return player1Win;
    }
    
    public int getPlayer2Wins() {
        return player2Win;
    }
    
    public int getRoundsToWin() {
        return roundsLeft;
    }
    
    public void setRoundsToWin(int rounds) {
        this.roundsLeft = rounds;
    }

}
