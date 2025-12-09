package testcases;
import BattleshipGame.Ship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {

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
}
