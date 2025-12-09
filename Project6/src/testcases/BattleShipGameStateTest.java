package testcases;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.BattleShipGameState;
import BattleshipGame.Ship;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link BattleshipGame.BattleShipGameState} class, which manages the
 * overall flow, turns, and state of a two-player game of Battleship.
 * @author Group Project Team
 */
public class BattleShipGameStateTest {

    /**
     * Tests the constructor and implicit {@code newGame} behavior to ensure the game
     * state is initialized correctly: player 0's turn, game not over, and no winner.
     */
    @Test
    void newGameResetsState() {
        BattleShipGameState gs = new BattleShipGameState();

        // ASSERT: Check initial state
        assertEquals(0, gs.getCurrentPlayer());
        assertFalse(gs.isGameOver());
        assertNull(gs.getWinner());
    }

    /**
     * Tests the core turn-switching logic of the {@code fire} method.
     * A valid shot (Hit or Miss) must switch the current player.
     */
    @Test
    void fireSwitchesPlayersOnValidShot() {
        BattleShipGameState gs = new BattleShipGameState();

        // ARRANGE: Set up deterministic boards
        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();

        // ARRANGE: Place one ship on each board
        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        assertEquals(0, gs.getCurrentPlayer());

        // ACT: Player 0 fires a valid shot (which is a Hit in this deterministic setup)
        BattleShipBoard.ShotResult r = gs.fire(0, 0); // P0 shoots P1's board (the opponent's board, which is Board 1) at (0, 0)
        assertTrue(r == BattleShipBoard.ShotResult.HIT || r == BattleShipBoard.ShotResult.SUNK);

        // ASSERT: Player should switch to 1
        assertEquals(1, gs.getCurrentPlayer());
    }

    /**
     * Tests the turn-switching rule where attempting to fire on an already tried cell
     * (resulting in {@code ALREADY_TRIED}) should **not** switch the current player,
     * allowing the current player to try again.
     */
    @Test
    void alreadyTriedDoesNotSwitchTurn() {
        BattleShipGameState gs = new BattleShipGameState();

        // ARRANGE: Set up boards and ships
        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();

        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        // ACT: P0 shoots (Miss) -> Turn switches to P1
        assertEquals(0, gs.getCurrentPlayer());
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 9));
        assertEquals(1, gs.getCurrentPlayer());

        // ACT: P1 shoots (Miss) -> Turn switches back to P0
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 0));
        assertEquals(0, gs.getCurrentPlayer());

        // ACT: P0 attempts to shoot the same cell P0 just shot (9, 9). This is an already tried cell on the opponent's (P1's) board.
        assertEquals(BattleShipBoard.ShotResult.ALREADY_TRIED, gs.fire(9, 9));

        // ASSERT: The turn must NOT switch, remaining with P0.
        assertEquals(0, gs.getCurrentPlayer());
    }


    /**
     * Tests the end-game condition: when the current player sinks the last ship on the
     * opponent's board, the game should immediately set {@code isGameOver} to true
     * and set the current player as the winner.
     */
    @Test
    void winnerSetWhenOpponentAllSunk() {
        BattleShipGameState gs = new BattleShipGameState();

        // ARRANGE: Set up boards and only one 2-segment ship on opponent's board (Board 1)
        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();

        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true))); // P0's ship (irrelevant)
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true))); // P1's ship (target)

        // ACT: P0 hits the first segment of P1's ship
        assertEquals(BattleShipBoard.ShotResult.HIT, gs.fire(0, 0));
        assertEquals(1, gs.getCurrentPlayer());

        // ACT: P1 misses to give turn back to P0
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 9));
        assertEquals(0, gs.getCurrentPlayer());

        // ACT: P0 hits the second segment, sinking the last ship on P1's board
        assertEquals(BattleShipBoard.ShotResult.SUNK, gs.fire(0, 1));

        // ASSERT: Game should be over, and P0 (the player who fired the sinking shot) is the winner
        assertTrue(gs.isGameOver());
        assertEquals(0, gs.getWinner());
    }

    /**
     * Tests the basic functionality of saving and deleting the game state.
     * This check confirms that the {@code hasSave} method correctly reflects the presence
     * or absence of a saved game file after calling {@code save()} and {@code deleteSave()}.
     */
    @Test
    void saveAndDeleteSaveBasicCheck() {
        BattleShipGameState gs = new BattleShipGameState();

        // ARRANGE: Ensure no save exists initially
        gs.deleteSave();
        assertFalse(gs.hasSave());

        // ARRANGE: Modify game state before saving
        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();
        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        // ACT: Save the game
        gs.save();
        // ASSERT: A save file should now exist
        assertTrue(gs.hasSave());

        // ACT: Delete the save
        gs.deleteSave();
        // ASSERT: The save file should no longer exist
        assertFalse(gs.hasSave());
    }
}