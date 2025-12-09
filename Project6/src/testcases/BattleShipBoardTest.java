package testcases;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.Ship;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BattleShipBoardTest {

    @Test
    void clearBoardResetsGridAndShips() {
        BattleShipBoard board = new BattleShipBoard(5);

        assertTrue(board.placeShip(new Ship(0, 0, 2, true)));
        assertFalse(board.getShips().isEmpty());

        board.clearBoard();

        assertTrue(board.getShips().isEmpty());
        for (int r = 0; r < board.getSize(); r++) {
            for (int c = 0; c < board.getSize(); c++) {
                assertEquals('W', board.getCell(r, c));
            }
        }
    }

    @Test
    void placeShipValidMarksCells() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        Ship s = new Ship(1, 1, 3, true);
        assertTrue(board.placeShip(s));

        assertEquals('S', board.getCell(1, 1));
        assertEquals('S', board.getCell(1, 2));
        assertEquals('S', board.getCell(1, 3));
    }

    @Test
    void placeShipOverlapFails() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        assertTrue(board.placeShip(new Ship(0, 0, 3, true)));
        assertFalse(board.placeShip(new Ship(0, 2, 3, false))); // overlaps at (0,2)
    }

    @Test
    void placeShipOutOfBoundsFails() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        assertFalse(board.placeShip(new Ship(4, 4, 2, true)));
        assertFalse(board.placeShip(new Ship(4, 4, 2, false)));
    }

    @Test
    void getCellOutOfBoundsReturnsWater() {
        BattleShipBoard board = new BattleShipBoard(5);

        assertEquals('W', board.getCell(-1, 0));
        assertEquals('W', board.getCell(0, -1));
        assertEquals('W', board.getCell(99, 0));
        assertEquals('W', board.getCell(0, 99));
    }

    @Test
    void shootMissMarksM() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        assertEquals(BattleShipBoard.ShotResult.MISS, board.shoot(2, 2));
        assertEquals('M', board.getCell(2, 2));
    }

    @Test
    void shootHitThenSunkWorks() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        assertTrue(board.placeShip(new Ship(0, 0, 2, true)));

        assertEquals(BattleShipBoard.ShotResult.HIT, board.shoot(0, 0));
        assertEquals('H', board.getCell(0, 0));

        assertEquals(BattleShipBoard.ShotResult.SUNK, board.shoot(0, 1));
        assertEquals('H', board.getCell(0, 1));

        assertTrue(board.allSunk());
    }

    @Test
    void shootAlreadyTriedWorks() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        assertEquals(BattleShipBoard.ShotResult.MISS, board.shoot(1, 1));
        assertEquals(BattleShipBoard.ShotResult.ALREADY_TRIED, board.shoot(1, 1));
    }
}
