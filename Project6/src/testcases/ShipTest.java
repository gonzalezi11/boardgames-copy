package testcases;
import BattleshipGame.Ship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {
	
	private final Ship horizontalShip = new Ship(5, 5, 3, true);   // Occupies (5, 5) to (5, 7)
    private final Ship verticalShip = new Ship(1, 2, 4, false);    // Occupies (1, 2) to (4, 2)
	
    @Test
    void constructorAndGettersWork() {
        Ship s = new Ship(1, 2, 3, true);

        assertEquals(1, s.getStartRow());
        assertEquals(2, s.getStartCol());
        assertEquals(3, s.getLength());
        assertTrue(s.isHorizontal());
        assertFalse(s.isSunk());
    }

    @Test
    void registerHitTracksSunkState() {
        Ship s = new Ship(0, 0, 2, true);

        // first hit
        assertTrue(s.registerHit(0, 0) || s.registerHit(0, 0)); 
        assertFalse(s.isSunk());

        // second hit
        assertTrue(s.registerHit(0, 1) || s.registerHit(0, 1));
        assertTrue(s.isSunk());
    }

    @Test
    void registerHitReturnsFalseWhenNotOnShip() {
        Ship s = new Ship(3, 3, 3, false); // vertical at (3,3)

        boolean hit = s.registerHit(0, 0);
        assertFalse(hit);
        assertFalse(s.isSunk());
    }
    
    /**
     * I added the following testcases to reach at least 90% coverage
     * @author Eva Lesko
     */
    
    /**
     * Tests initialization and getters for a vertical ship, covering the non-horizontal branch.
     */
    @Test
    void constructorAndGetters_VerticalShip() {
        assertEquals(1, verticalShip.getStartRow());
        assertEquals(2, verticalShip.getStartCol());
        assertEquals(4, verticalShip.getLength());
        assertFalse(verticalShip.isHorizontal());
        assertFalse(verticalShip.isSunk());
    }

    /**
     * Tests all hit/miss conditions for the occupies(row, col) method for a horizontal ship.
     */
    @Test
    void occupies_HorizontalShipLogic() {
        // Ship is at (5, 5), (5, 6), (5, 7)

        // HIT: Valid coordinate inside range
        assertTrue(horizontalShip.occupies(5, 6), "Should occupy (5, 6).");

        // MISS (Wrong Row): Wrong row, correct column range
        assertFalse(horizontalShip.occupies(6, 6), "Should not occupy wrong row (6, 6).");
        
        // MISS (Before Start): Correct row, column before start
        assertFalse(horizontalShip.occupies(5, 4), "Should not occupy before start col (5, 4).");
        
        // MISS (After End): Correct row, column after end
        assertFalse(horizontalShip.occupies(5, 8), "Should not occupy after end col (5, 8).");
    }

    /**
     * Tests all hit/miss conditions for the occupies(row, col) method for a vertical ship.
     */
    @Test
    void occupies_VerticalShipLogic() {
        // Ship is at (1, 2), (2, 2), (3, 2), (4, 2)

        // HIT: Valid coordinate inside range
        assertTrue(verticalShip.occupies(3, 2), "Should occupy (3, 2).");
        
        // MISS (Wrong Column): Wrong column, correct row range
        assertFalse(verticalShip.occupies(3, 3), "Should not occupy wrong col (3, 3).");
        
        // MISS (Before Start): Correct col, row before start
        assertFalse(verticalShip.occupies(0, 2), "Should not occupy before start row (0, 2).");
        
        // MISS (After End): Correct col, row after end
        assertFalse(verticalShip.occupies(5, 2), "Should not occupy after end row (5, 2).");
    }

    /**
     * Tests hit registration, index calculation, and sinking for a vertical ship.
     */
    @Test
    void registerHit_VerticalShip_TracksIndexAndSinks() {
        // Ship is at (1, 2), (2, 2), (3, 2), (4, 2). Length 4. Indices 0-3.

        // Hit 1 (Index 2)
        assertTrue(verticalShip.registerHit(3, 2), "Hit at (3, 2) should succeed.");
        assertFalse(verticalShip.isSunk());
        
        // Hit 2 (Index 0)
        assertTrue(verticalShip.registerHit(1, 2), "Hit at (1, 2) should succeed.");
        assertFalse(verticalShip.isSunk());

        // Hit 3 (Index 3)
        assertTrue(verticalShip.registerHit(4, 2), "Hit at (4, 2) should succeed.");
        assertFalse(verticalShip.isSunk());

        // Hit 4 (Index 1) - Sinks the ship, covering the full isSunk loop
        assertTrue(verticalShip.registerHit(2, 2), "Hit at (2, 2) should succeed.");
        assertTrue(verticalShip.isSunk(), "Ship must be sunk after all 4 hits.");
    }
}
