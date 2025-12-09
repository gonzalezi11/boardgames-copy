package StreetCraps;

import java.io.Serializable;
import java.util.Random;


/**
 *  Dice class dice object for rolling, setting and getting a dices value.
 *  
 * @author Ignacio Gonzalez
 */


@SuppressWarnings("serial")
public class Dice implements Serializable {
	private int value;
	private Random random;
	
	public Dice() {
		this.value = 1;
		this.random = new Random();
		
		
	}
	
	public void roll() {
		// add one to get 1 - 6
		this.value= random.nextInt(6) + 1;
	}
	
	public int getValue() {
		return value;
	}

	public void setValue(int value) {
		if (value >= 1   && value <= 6) {
			this.value = value;
		}
		
	}

}
