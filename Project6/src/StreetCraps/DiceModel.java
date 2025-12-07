package StreetCraps;

import java.io.Serializable;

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

	public DiceModel() {
		die1 = new Dice();
		die2 = new Dice();
		curPhase = COME_OUT;
		point = null;
		gameOver = false;
		result = RESULT_CONTINUE;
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
	
	public void newGame() {
		curPhase = COME_OUT;
        point = null;
        gameOver = false;
        result = RESULT_CONTINUE;
        die1.setValue(1);
        die2.setValue(1);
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
	
}
