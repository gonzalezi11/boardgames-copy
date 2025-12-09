package testcases;

import BattleshipGame.BattleShipBoard;
import BattleshipGame.BattleShipGameState;
import BattleshipGame.Ship;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach; 
import org.junit.jupiter.api.io.TempDir; 

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link BattleshipGame.BattleShipGameState} class, which manages the
 * overall flow, turns, and state of a two-player game of Battleship.
 * @author Caden Kim
 */
public class BattleShipGameStateTest {

    private BattleShipGameState gs;
    
    @TempDir
    Path tempDir;

    /**
     * Sets up a new, clean game state before each test.
     */
    @BeforeEach
    void setUp() {
        gs = new BattleShipGameState();
        // Clear boards for deterministic testing
        gs.getBoard(0).clearBoard();
        gs.getBoard(1).clearBoard();
        // Ensure no leftover save file interferes
        gs.deleteSave(); 
    }
    
    /**
     * Tests the constructor and implicit {@code newGame} behavior to ensure the game
     * state is initialized correctly: player 0's turn, game not over, and no winner.
     */
    @Test
    void newGameResetsState() {
        BattleShipGameState newGs = new BattleShipGameState();

        // ASSERT: Check initial state
        assertEquals(0, newGs.getCurrentPlayer());
        assertFalse(newGs.isGameOver());
        assertNull(newGs.getWinner());
    }

    /**
     * Tests that a MISS shot result correctly switches the current player's turn.
     */
    @Test
    void fireMissSwitchesPlayers() {
        // ARRANGE: Place ships (though miss location is outside ships)
        assertTrue(gs.getBoard(0).placeShip(new Ship(0, 0, 1, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 1, true)));

        // P0 shoots a cell that is Water ('W')
        assertEquals(0, gs.getCurrentPlayer());
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 9)); // P0 shoots P1's board at (9, 9)

        // ASSERT: Turn must switch to P1
        assertEquals(1, gs.getCurrentPlayer());

        // P1 shoots a cell that is Water ('W')
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 8)); // P1 shoots P0's board at (9, 8)

        // ASSERT: Turn must switch back to P0
        assertEquals(0, gs.getCurrentPlayer());
    }
    /**
     * Tests the core turn-switching logic of the {@code fire} method.
     * A valid shot (Hit or Miss) must switch the current player.
     */
    @Test
    void fireSwitchesPlayersOnValidShot() {
        // ARRANGE: Place one ship on each board
        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        assertEquals(0, gs.getCurrentPlayer());

        // ACT: Player 0 fires a valid shot (which is a Hit in this deterministic setup)
        BattleShipBoard.ShotResult r = gs.fire(0, 0); 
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
        // ARRANGE: Set up boards and ships
        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true)));
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true)));

        // P0 shoots (Miss) -> Turn switches to P1
        assertEquals(0, gs.getCurrentPlayer());
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 9));
        assertEquals(1, gs.getCurrentPlayer());

        // P1 shoots (Miss) -> Turn switches back to P0
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 0));
        assertEquals(0, gs.getCurrentPlayer());

        // ACT: P0 attempts to shoot the same cell P0 just shot (9, 9).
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
        // ARRANGE: Only one 2-segment ship on opponent's board (Board 1)
        assertTrue(gs.getBoard(0).placeShip(new Ship(5, 5, 2, true))); 
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 2, true))); 

        // ACT: P0 hits the first segment of P1's ship
        assertEquals(BattleShipBoard.ShotResult.HIT, gs.fire(0, 0));
        assertEquals(1, gs.getCurrentPlayer());

        // ACT: P1 misses to give turn back to P0
        assertEquals(BattleShipBoard.ShotResult.MISS, gs.fire(9, 9));
        assertEquals(0, gs.getCurrentPlayer());

        // ACT: P0 hits the second segment, sinking the last ship on P1's board
        assertEquals(BattleShipBoard.ShotResult.SUNK, gs.fire(0, 1));

        // ASSERT: Game should be over, and P0 is the winner
        assertTrue(gs.isGameOver());
        assertEquals(0, gs.getWinner());
    }

    /**
     * Tests the basic functionality of saving and deleting the game state.
     */
    @Test
    void saveAndDeleteSaveBasicCheck() {
        // ARRANGE: Ensure no save exists initially
        gs.deleteSave();
        assertFalse(gs.hasSave());

        // ARRANGE: Modify game state before saving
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
    
    /**
     * I added the following testcases to reach at least 90% coverage
     * @author Eva Lesko
     */
    
    /**
     * Tests the fire method's guard clause: firing when the game is already over.
     */
    @Test
    void fireReturnsAlreadyTriedIfGameOver() {
        // ARRANGE: Set the game to an 'over' state
        gs.getBoard(1).placeShip(new Ship(0, 0, 1, true));
        gs.fire(0, 0); // P0 sinks the last ship
        assertTrue(gs.isGameOver());

        // ACT/ASSERT: Attempt to fire again
        assertEquals(BattleShipBoard.ShotResult.ALREADY_TRIED, gs.fire(1, 1), "Should return ALREADY_TRIED if game is over.");
        // Should not change the winner or player
        assertEquals(0, gs.getWinner());
    }

    /**
     * Tests that the game state is correctly saved and restored via load().
     * This covers the successful path of the load() method.
     */
    @Test
    void saveAndLoadGameRestoresState() {
        // ARRANGE: Set up a game and change its state
        gs.getBoard(1).placeShip(new Ship(0, 0, 2, true));
        gs.fire(0, 0); // P0 hits P1's ship -> Turn switches to P1
        
        // Assert modified state
        assertEquals(1, gs.getCurrentPlayer(), "P1's turn before save.");
        
        // ACT: Save the state
        gs.save();

        // ACT: Create a new instance and load
        BattleShipGameState loadedGs = BattleShipGameState.load();

        // ASSERT: Verify the loaded state matches the original modified state
        assertEquals(1, loadedGs.getCurrentPlayer(), "Loaded player turn must be P1.");
        assertEquals('H', loadedGs.getBoard(1).getCell(0, 0), "Loaded board must reflect the hit.");
        
        // Cleanup
        loadedGs.deleteSave();
    }

    /**
     * Tests the save method's guard clause: saving when the game is over.
     * This also tests the deleteSave() logic after a win.
     */
    @Test
    void saveDeletesFileIfGameOver() {
        // ARRANGE: Set the game to over state (which auto-deletes a save if present)
        gs.getBoard(1).placeShip(new Ship(0, 0, 1, true));
        gs.deleteSave(); // Ensure no save exists initially
        gs.fire(0, 0); // P0 sinks the last ship (gameOver = true, deleteSave() called)
        
        assertFalse(gs.hasSave(), "Save file should be deleted upon game end.");
        
        // ACT: Try to save the over game state
        gs.save();
        
        // ASSERT: Still no save file, as save() checked gameOver and exited/deleted.
        assertFalse(gs.hasSave(), "No save file should exist after attempting to save an over game.");
    }
    
    /**
     * Tests the load() method when no save file is present.
     */
    @Test
    void loadReturnsNewGameIfNoSaveExists() {
        gs.deleteSave();
        assertFalse(gs.hasSave());

        // ACT: Attempt to load when no file exists
        BattleShipGameState loadedGs = BattleShipGameState.load();

        // ASSERT: Should return a new, clean game state
        assertNotNull(loadedGs);
        assertFalse(loadedGs.isGameOver());
        assertEquals(0, loadedGs.getCurrentPlayer());
        assertNull(loadedGs.getWinner());
    }
    
    /**
     * Tests the internal board management to ensure P0 firing at P1's board does not
     * accidentally modify P0's own board.
     */
    @Test
    void separateBoardsAreManagedCorrectly() {
        // ARRANGE: Place ships at the same location on both boards
        assertTrue(gs.getBoard(0).placeShip(new Ship(0, 0, 1, true))); // P0's ship
        assertTrue(gs.getBoard(1).placeShip(new Ship(0, 0, 1, true))); // P1's ship

        // ACT: P0 fires a shot at (0, 0) (P1's board)
        gs.fire(0, 0); 
        
        // ASSERT: P1's board (the target) is affected ('H' from sunk)
        assertEquals('H', gs.getBoard(1).getCell(0, 0), "P1's board should reflect the hit/sunk status.");
        
        // ASSERT: P0's board (the shooter's own board) is NOT affected ('S' for ship)
        assertEquals('S', gs.getBoard(0).getCell(0, 0), "P0's own ship at (0, 0) must remain intact.");
    }
    
    /**
     * Tests the catch block by forcing an IOException during the save operation.
     * This is typically done by making the system path unwritable or passing a bad path.
     * This test relies on the underlying OS blocking write operations to the root directory.
     */
    @Test
    void save_IOException_PrintsErrorAndCompletes() {
        // This test case literally took FOREVER to figure out how to write, bc I had never
    	// done something like this before, but I got to 92.2% with this test case so SLAY!
        String originalUserHome = System.getProperty("user.home");
        
        // Set user.home to a deeply invalid, nonexistent directory name 
        // that will fail FileOutputStream (e.g., restricted system path).
        // This is the closest we can get to reliably triggering the error.
        System.setProperty("user.home", "/nonexistent/restricted/path/to/fail/save");
        
        // Capture System.err output to verify the error message was printed
        java.io.ByteArrayOutputStream errContent = new java.io.ByteArrayOutputStream();
        System.setErr(new java.io.PrintStream(errContent));

        try {
            // ACT: Call save() (game not over)
            gs.save();

            // ASSERT: Check that the error message was printed to System.err
            String output = errContent.toString();
            assertTrue(output.contains("Could not save Battleship game:"), 
                "System.err should contain the IOException message.");

        } finally {
            // CLEANUP: Restore original system properties and streams
            if (originalUserHome != null) {
                System.setProperty("user.home", originalUserHome);
            } else {
                System.clearProperty("user.home");
            }
            System.setErr(System.err); // Restore original System.err
        }
    }
}