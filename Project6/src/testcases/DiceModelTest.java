package testcases;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import StreetCraps.DiceModel;

public class DiceModelTest {
	DiceModel model = new DiceModel();

	@Test
	public void gameOver() {
		assertFalse(model.isGameOver());

	}

	@Test
	public void testResult() {
		assertEquals(0, model.getResult());
	}

	@Test
	public void testGetDie1() {
		int value = model.getDie1Value();
		assertTrue(value >= 1 && value <= 6);
	}

	@Test
	public void testGetDie2() {
		int value = model.getDie2Value();
		assertTrue(value >= 1 && value <= 6);
	}

	@Test
	public void testGetSum() {
		int sum = model.getSum();
		assertTrue(sum >= 2 && sum <= 12);
	}

	@Test
	public void testRoll() {
		model.roll();
		int sum = model.getSum();
		assertTrue(sum >= 2 && sum <= 12);
	}

	@Test
	public void testNewGame() {
		model.roll();
		model.newGame();

		assertEquals(DiceModel.COME_OUT, model.getCurrentPhase());
		assertEquals(null, model.getPoint());
		assertFalse(model.isGameOver());
		assertEquals(DiceModel.RESULT_CONTINUE, model.getResult());
		assertEquals(1, model.getDie1Value());
		assertEquals(1, model.getDie2Value());
	}

	@Test
	public void testComeOutWin() {
		int result = model.roll();
		while (model.getSum() != 7 && model.getSum() != 11) {
			model = new DiceModel();
			result = model.roll();
		}
		assertEquals(DiceModel.RESULT_WIN, result);
		assertTrue(model.isGameOver());
	}

	@Test
	public void testComeOutLose() {
		int result = model.roll();
		int sum = model.getSum();
		while (sum != 2 && sum != 3 && sum != 12) {
			model = new DiceModel();
			result = model.roll();
			sum = model.getSum();
		}
		assertEquals(DiceModel.RESULT_LOSE, result);
		assertTrue(model.isGameOver());

	}

	@Test
	public void testPointPhaseWin() {
		DiceModel testModel;

		do {
			testModel = new DiceModel();
			testModel.roll();
		} while (testModel.isGameOver());

		int point = testModel.getPoint();

		// roll until we get a point
		while (!testModel.isGameOver()) {
			testModel.roll();
		}

		// keep going until win
		while (testModel.getResult() != DiceModel.RESULT_WIN) {
			do {
				testModel = new DiceModel();
				testModel.roll();
			} while (testModel.isGameOver());

			while (!testModel.isGameOver()) {
				testModel.roll();
			}
		}

		assertEquals(DiceModel.RESULT_WIN, testModel.getResult());
		assertTrue(testModel.isGameOver());
	}

	@Test
	public void testPointPhaseLose() {
		DiceModel testModel = new DiceModel();
		testModel.roll();
		int result;

		// keep making a new game until we get a point
		do {
			testModel = new DiceModel();
			result = testModel.roll();
		} while (testModel.isGameOver());

		int point = testModel.getPoint();

		// go until you lose
		while (testModel.getSum() != 7) {
			if (testModel.getSum() == point) {
				// we won so start over
				testModel = new DiceModel();
				testModel.roll();

				do {
					testModel = new DiceModel();
					result = testModel.roll();
				} while (testModel.isGameOver());

				point = testModel.getPoint();
			}
			testModel.roll();
		}

		assertEquals(DiceModel.RESULT_LOSE, testModel.getResult());
		assertTrue(testModel.isGameOver());
	}

	@Test
	public void testInitialPlayer() {
		assertEquals(1, model.getCurrentPlayer());
	}

	@Test
	public void testScores() {
		assertEquals(0, model.getPlayer1Wins());
		assertEquals(0, model.getPlayer2Wins());

	}

	@Test
	public void testSetRoundsLeft() {
		model.setRoundsToWin(5);
		assertEquals(5, model.getRoundsToWin());
	}

	@Test
	public void testSwitchPlayer() {
		assertEquals(1, model.getCurrentPlayer());

		model.switchPlayer();
		assertEquals(2, model.getCurrentPlayer());

		model.switchPlayer();
		assertEquals(1, model.getCurrentPlayer());
	}

	@Test
	public void testNewMatch() {
		model.switchPlayer(); 

		model.newMatch();

		assertEquals(1, model.getCurrentPlayer());
		assertEquals(0, model.getPlayer1Wins());
		assertEquals(0, model.getPlayer2Wins());
		assertEquals(DiceModel.COME_OUT, model.getCurrentPhase());
	}
	
	@Test
	public void testIsMatchOver() {
		 assertFalse(model.isMatchOver());
	}
	
	@Test
    public void testGetWinner() {
        assertEquals(0, model.getWinner());
    }
	

}
