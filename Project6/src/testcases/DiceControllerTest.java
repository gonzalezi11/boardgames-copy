package testcases;
import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

public class DiceControllerTest {
	DiceController controller = new DiceController();

	

	@Test
	public void gameOver() {
		assertFalse(controller.isGameOver());

	}

	@Test
	public void testResult() {
		assertEquals(0, controller.getResult());
	}

	@Test
	public void testGetDie1() {
		int value = controller.getDie1();
		assertTrue(value >= 1 && value <= 6);
	}

	@Test
	public void testGetDie2() {
		int value = controller.getDie2();
		assertTrue(value >= 1 && value <= 6);
	}

	@Test
	public void testGetSum() {
		int sum = controller.getSum();
		assertTrue(sum >= 2 && sum <= 12);
	}

	@Test
	public void testRoll() {
		controller.roll();
		int sum = controller.getSum();
		assertTrue(sum >= 2 && sum <= 12);
	}

	@Test
	public void testNewGame() {
		controller.roll();
		controller.newGame();

		assertEquals(DiceModel.COME_OUT, controller.getCurrentPhase());
		assertEquals(null, controller.getPoint());
		assertFalse(controller.isGameOver());
		assertEquals(DiceModel.RESULT_CONTINUE, controller.getResult());
		assertEquals(1, controller.getDie1());
		assertEquals(1, controller.getDie2());
	}

	@Test
	public void testSaveAndLoadGame() throws Exception {
		// get a point
		do {
			controller.newGame();
			controller.roll();
		} while (controller.isGameOver());

		int point = controller.getPoint();
		int phase = controller.getCurrentPhase();

		// save the game
		controller.saveGame();
		assertTrue(controller.fileExists());

		// load the saved game
		DiceController loaded = new DiceController();
		assertEquals(Integer.valueOf(point), loaded.getPoint());
		assertEquals(phase, loaded.getCurrentPhase());

	}

	@Test
	public void testSaveGameWhenGameOver() throws Exception {
		// go until game over
		while (!controller.isGameOver()) {
			controller.roll();
		}

		// file should be deleted
		controller.saveGame();
		assertFalse(controller.fileExists());
	}

	@Test
	public void testDeleteSave() throws Exception {
		// save a game first
		do {
			controller.newGame();
			controller.roll();
		} while (controller.isGameOver());

		controller.saveGame();
		assertTrue(controller.fileExists());

		controller.deleteSave();
		assertFalse(controller.fileExists());
	}

	@Test
	public void testConstructorWithModel() {
		DiceModel model = new DiceModel();
		DiceController temp = new DiceController(model);
		assertEquals(DiceModel.COME_OUT, temp.getCurrentPhase());
	}

	@Test
	public void testFileExists() {
		controller.deleteSave();
		assertFalse(controller.fileExists());
	}

	@Test
	public void testGameEnded() throws Exception {
		do {
			controller.newGame();
			controller.roll();
		} while (controller.isGameOver());

		controller.saveGame();

		// game has ended should delete save
		controller.gameEnded();
		assertFalse(controller.fileExists());
	}
	
	
	@Test
	public void testIsMatchOver() {
		 assertFalse(controller.isMatchOver());
	}
	
	@Test
    public void testGetWinner() {
        assertEquals(0, controller.getMatchWinner());
    }
	
	@Test
	public void testSwitchPlayer() {
		assertEquals(1, controller.getCurrentPlayer());

		controller.switchPlayer();
		assertEquals(2, controller.getCurrentPlayer());

		controller.switchPlayer();
		assertEquals(1, controller.getCurrentPlayer());
	}

	@Test
	public void testNewMatch() {
		controller.switchPlayer(); 

		controller.newMatch();

		assertEquals(1, controller.getCurrentPlayer());
		assertEquals(0, controller.getPlayer1Wins());
		assertEquals(0, controller.getPlayer2Wins());
		assertEquals(DiceModel.COME_OUT, controller.getCurrentPhase());
	}
	@Test
	public void testInitialPlayer() {
		assertEquals(1, controller.getCurrentPlayer());
	}

	@Test
	public void testScores() {
		assertEquals(0, controller.getPlayer1Wins());
		assertEquals(0, controller.getPlayer2Wins());

	}


}
