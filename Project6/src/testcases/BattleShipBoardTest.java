package testcases;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.Ship;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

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
    
    /**
     * I added the following testcases to reach at least 90% coverage
     * @author Eva Lesko
     */
    
    /**
     * Tests the no-argument constructor to ensure the default size (10) is used.
     */
    @Test
    void constructor_NoArg_UsesDefaultSize() {
        BattleShipBoard board = new BattleShipBoard();
        assertEquals(10, board.getSize());
        // Tests clearBoard called in constructor
        // Just to make sure the set up is correct
        assertEquals('W', board.getCell(0, 0));
    }

    /**
     * Tests the placeShip helper method that takes individual coordinates.
     */
    @Test
    void placeShip_WithCoordinates_Works() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();

        // Place a vertical ship using the coordinate helper
        assertTrue(board.placeShip(1, 1, 3, false));

        // Check cells and count
        assertEquals('S', board.getCell(1, 1));
        assertEquals('S', board.getCell(2, 1));
        assertEquals('S', board.getCell(3, 1));
        assertEquals(1, board.getShips().size());
    }

    /**
     * Tests successful placement of an entire custom fleet using placeFleet.
     */
    @Test
    void placeFleet_SuccessfulPlacement() {
        BattleShipBoard board = new BattleShipBoard(10);
        List<Ship> fleet = new ArrayList<>();
        fleet.add(new Ship(0, 0, 2, true));
        fleet.add(new Ship(1, 0, 3, true));

        // setup
        assertTrue(board.placeFleet(fleet));

        assertEquals(2, board.getShips().size());
        assertEquals('S', board.getCell(1, 2)); // Check a cell from the second ship
    }

    /**
     * Tests failed placement of a fleet, ensuring the board is cleared on failure.
     */
    @Test
    void placeFleet_FailsAndClearsBoard() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.placeShip(new Ship(0, 0, 1, true)); // Place a ship before the fail
        
        List<Ship> fleet = new ArrayList<>();
        fleet.add(new Ship(0, 0, 2, true)); // Valid ship 1 (will be placed)
        fleet.add(new Ship(0, 1, 3, true)); // Invalid ship 2 (overlaps ship 1)

        // set up
        assertFalse(board.placeFleet(fleet));

        //The board should be empty because the fail safe cleared the board.
        assertTrue(board.getShips().isEmpty());
        assertEquals('W', board.getCell(0, 0));
    }

    /**
     * Tests the happy path for placeDefaultFleet.
     */
    @Test
    void placeDefaultFleet_SuccessfulPlacement() {
        BattleShipBoard board = new BattleShipBoard(10);
        
        List<Ship> placements = new ArrayList<>();
        // Match default lengths: 2, 3, 3, 4, 5
        placements.add(new Ship(0, 0, 2, true));
        placements.add(new Ship(1, 0, 3, true));
        placements.add(new Ship(2, 0, 3, true));
        placements.add(new Ship(3, 0, 4, true));
        placements.add(new Ship(4, 0, 5, true));

        // set up
        assertTrue(board.placeDefaultFleet(placements));

        // assert equals statments 
        assertEquals(5, board.getShips().size());
        assertEquals(5, board.getDefaultShipLengths().length);
    }
    
    /**
     * Tests failure paths for placeDefaultFleet (null, wrong count, wrong length).
     */
    @Test
    void placeDefaultFleet_FailureConditions() {
        BattleShipBoard board = new BattleShipBoard(10);
        
        // Null input
        assertFalse(board.placeDefaultFleet(null), "Should fail with null input.");
        
        //Wrong count
        List<Ship> wrongCount = new ArrayList<>();
        wrongCount.add(new Ship(0, 0, 2, true));
        assertFalse(board.placeDefaultFleet(wrongCount), "Should fail with wrong number of ships.");

        //Wrong length
        List<Ship> wrongLength = new ArrayList<>();
        wrongLength.add(new Ship(0, 0, 1, true)); // Wrong length (1 instead of 2)
        wrongLength.add(new Ship(1, 0, 3, true));
        wrongLength.add(new Ship(2, 0, 3, true));
        wrongLength.add(new Ship(3, 0, 4, true));
        wrongLength.add(new Ship(4, 0, 5, true));
        assertFalse(board.placeDefaultFleet(wrongLength), "Should fail if ship lengths do not match defaults.");
    }

    /**
     * Tests that randomizeFleet places the correct number of ships (5) and clears the board first.
     */
    @Test
    void randomizeFleet_PlacesAllDefaultShips() {
        BattleShipBoard board = new BattleShipBoard(10);
        board.placeShip(new Ship(0, 0, 1, true)); // Place a test ship
        
        // setup
        board.randomizeFleet();

        //Check that the board was cleared and 5 new ships were placed.
        assertEquals(5, board.getShips().size(), "RandomizeFleet must place the 5 default ships.");
        assertFalse(board.allSunk(), "New fleet should not be sunk immediately.");
    }
    
    /**
     * Tests the shoot path where a cell is marked as 'S' but is NOT registered by any ship's registerHit.
     * This covers an essential defensive branch that theoretically shouldn't happen.
     */
    @Test
    void shoot_HitNotRegistered_ReturnsHit() {
        BattleShipBoard board = new BattleShipBoard(5);
        board.clearBoard();
        
        // Place a ship that will only register a hit at (0, 0) for this test's purpose
        Ship s = new Ship(0, 0, 1, true) {
            // Override registerHit to always return false, even if occupied
            @Override
            public boolean registerHit(int row, int col) {
                return false; 
            }
        };
        assertTrue(board.placeShip(s));
        
        //Shoot the ship cell 'S'
        assertEquals(BattleShipBoard.ShotResult.HIT, board.shoot(0, 0));
        
        //Grid cell is marked 'H', but because registerHit returned false, 
        // the code falls through the loop and returns HIT.
        assertEquals('H', board.getCell(0, 0));
    }
    
    /**
     * Tests allSunk() for both true and false conditions when ships are present.
     */
    @Test
    void allSunk_TracksState() {
        BattleShipBoard board = new BattleShipBoard(2);
        board.clearBoard();

        //Place one small ship
        Ship s = new Ship(0, 0, 1, true);
        assertTrue(board.placeShip(s));
        
        //Assert that its not sunk initially
        assertFalse(board.allSunk(), "allSunk must be false when a ship is present and not sunk.");

        // Now we sink the ship
        board.shoot(0, 0); 

        // Make sure it actually sunk lol
        assertTrue(board.allSunk(), "allSunk must be true when all ships are sunk.");
    }
    
    
    
    
    
}