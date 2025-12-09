package testcases;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.BattleShipGameState;
import BattleshipGame.Ship;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BattleShipGameStateTest {

    @Test
    void newGameResetsState() {
        BattleShipGameState gs = new BattleShipGameState();

        assertEquals(0, gs.getCurrentPlayer());
        assertFalse(gs.isGameOver());
        assertNull(gs.getWinner());
    }

    @Test
    void fireSwitchesPlayersOnValidShot() {
        BattleShipGameState gs = new BattleShipGameState();

        // Make boards deterministic
        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();

        // Put one ship on each board
        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        assertEquals(0, gs.getCurrentPlayer());

        BattleShipBoard.ShotResult r = gs.fire(0, 0); // P1 shoots P2
        assertTrue(r == BattleShipBoard.ShotResult.HIT || r == BattleShipBoard.ShotResult.SUNK);

        assertEquals(1, gs.getCurrentPlayer());
    }

    @Test
    void alreadyTriedDoesNotSwitchTurn() {
        BattleShipGameState gs = new BattleShipGameState();

        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();

        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        assertEquals(0, gs.getCurrentPlayer());
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 9));
        assertEquals(1, gs.getCurrentPlayer());

        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 0));
        assertEquals(0, gs.getCurrentPlayer());

        assertEquals(BattleShipBoard.ShotResult.ALREADY_TRIED, gs.fire(9, 9));

        assertEquals(0, gs.getCurrentPlayer());
    }


    @Test
    void winnerSetWhenOpponentAllSunk() {
        BattleShipGameState gs = new BattleShipGameState();

        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();

        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        // P1 hit
        assertEquals(BattleShipBoard.ShotResult.HIT, gs.fire(0, 0));
        assertEquals(1, gs.getCurrentPlayer());

        // P2 miss to give turn back
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 9));
        assertEquals(0, gs.getCurrentPlayer());

        // P1 sinks last ship
        assertEquals(BattleShipBoard.ShotResult.SUNK, gs.fire(0, 1));

        assertTrue(gs.isGameOver());
        assertEquals(0, gs.getWinner());
    }

    @Test
    void saveAndDeleteSaveBasicCheck() {
        BattleShipGameState gs = new BattleShipGameState();

        gs.deleteSave();
        assertFalse(gs.hasSave());

        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();
        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        gs.save();
        assertTrue(gs.hasSave());

        gs.deleteSave();
        assertFalse(gs.hasSave());
    }
}
