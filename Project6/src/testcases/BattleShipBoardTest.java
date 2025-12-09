package testcases;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.Ship;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link BattleshipGame.BattleShipBoard} class, covering its core functionality
 * including board initialization, ship placement rules, and the shooting mechanism.
 * @author Group Project Team
 */
public class BattleShipBoardTest {

    /**
     * Tests the {@code clearBoard()} method to ensure it successfully resets the game state.
     * This includes emptying the list of placed ships and setting all cells in the grid back to 'W' (Water).
     */
    @Test
    void clearBoardResetsGridAndShips() {
        BattleShipBoard board = new BattleShipBoard(5);

        // ACT: Place a ship to change the state
        assertTrue(board.placeShip(new Ship(0, 0, 2, true)));
        assertFalse(board.getShips().isEmpty());

        // ACT: Clear the board
        board.clearBoard();

        // ASSERT: Check if ships list is empty
        assertTrue(board.getShips().isEmpty());
        // ASSERT: Check if all cells are reset to Water ('W')
        for (int r = 0; r < board.getSize(); r++) {
            for (int c = 0; c < board.getSize(); c++) {
                assertEquals('W', board.getCell(r, c));
            }
        }
    }

    /**
     * Tests the {@code placeShip()} method with a valid placement, verifying that the
     * board cells corresponding to the ship's location are correctly marked with 'S' (Ship).
     */
    @Test
    void placeShipValidMarksCells() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        // ACT: Place a horizontal ship of length 3 at (1, 1)
        Ship s = new Ship(1, 1, 3, true);
        assertTrue(board.placeShip(s));

        // ASSERT: Check if the ship cells are marked 'S'
        assertEquals('S', board.getCell(1, 1));
        assertEquals('S', board.getCell(1, 2));
        assertEquals('S', board.getCell(1, 3));
    }

    /**
     * Tests the placement validation logic to ensure that placing a ship that overlaps
     * with an already placed ship fails.
     */
    @Test
    void placeShipOverlapFails() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        // ACT: Place first ship successfully
        assertTrue(board.placeShip(new Ship(0, 0, 3, true)));
        
        // ASSERT: Attempt to place a second ship that overlaps at (0, 2) and verify it fails
        assertFalse(board.placeShip(new Ship(0, 2, 3, false))); 
    }

    /**
     * Tests the placement validation logic to ensure that placing a ship partially or fully
     * outside the board boundaries fails.
     */
    @Test
    void placeShipOutOfBoundsFails() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        // ASSERT: Ship extending horizontally out of bounds (4, 4) to (4, 5) fails
        assertFalse(board.placeShip(new Ship(4, 4, 2, true)));
        // ASSERT: Ship extending vertically out of bounds (4, 4) to (5, 4) fails
        assertFalse(board.placeShip(new Ship(4, 4, 2, false)));
    }

    /**
     * Tests the {@code getCell()} method's boundary check, ensuring that querying a cell
     * outside the board size returns the default 'W' (Water) value without throwing an exception.
     */
    @Test
    void getCellOutOfBoundsReturnsWater() {
        BattleShipBoard board = new BattleShipBoard(5);

        // ASSERT: Check various out-of-bounds coordinates
        assertEquals('W', board.getCell(-1, 0));
        assertEquals('W', board.getCell(0, -1));
        assertEquals('W', board.getCell(99, 0));
        assertEquals('W', board.getCell(0, 99));
    }

    /**
     * Tests the {@code shoot()} method when a shot misses a ship, verifying the result
     * and that the board cell is updated to 'M' (Miss).
     */
    @Test
    void shootMissMarksM() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        // ACT: Shoot at an empty water cell
        assertEquals(BattleShipBoard.ShotResult.MISS, board.shoot(2, 2));
        
        // ASSERT: Check if the cell is marked 'M'
        assertEquals('M', board.getCell(2, 2));
    }

    /**
     * Tests the complete life cycle of a ship being hit and then sunk, verifying the
     * sequence of shot results and the final game state (allSunk).
     */
    @Test
    void shootHitThenSunkWorks() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        // ARRANGE: Place a ship of length 2
        assertTrue(board.placeShip(new Ship(0, 0, 2, true)));

        // ACT: Shoot first segment (Hit)
        assertEquals(BattleShipBoard.ShotResult.HIT, board.shoot(0, 0));
        assertEquals('H', board.getCell(0, 0));

        // ACT: Shoot second segment (Sunk)
        assertEquals(BattleShipBoard.ShotResult.SUNK, board.shoot(0, 1));
        assertEquals('H', board.getCell(0, 1));

        // ASSERT: Check that all ships are now sunk
        assertTrue(board.allSunk());
    }

    /**
     * Tests the {@code shoot()} method to ensure that shooting an already hit or missed
     * location returns the {@code ALREADY_TRIED} result.
     */
    @Test
    void shootAlreadyTriedWorks() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        // ACT: First shot (Miss)
        assertEquals(BattleShipBoard.ShotResult.MISS, board.shoot(1, 1));
        
        // ACT/ASSERT: Second shot at the same location
        assertEquals(BattleShipBoard.ShotResult.ALREADY_TRIED, board.shoot(1, 1));
    }
}