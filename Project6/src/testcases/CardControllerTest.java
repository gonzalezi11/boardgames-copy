package testcases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import BlackJack.CardController;
import BlackJack.CardGameModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Unit tests for the {@link BlackJack.CardController} class, focusing on save/load 
 * functionality and delegation to the {@link BlackJack.CardGameModel}.
 * These tests rely on creating/deleting a file named "card_save.dat" 
 * in the current working directory.
 * @author Group Project Team
 */
public class CardControllerTest {

    private final String SAVE_FILE = "card_save.dat";

    /**
     * Ensures the save file is deleted before and after every test to maintain a clean state.
     */
    @AfterEach
    @BeforeEach
    void cleanUp() {
        File file = new File(SAVE_FILE);
        if (file.exists()) {
            file.delete();
        }
    }


    /** Tests the constructor's default behavior when no save file exists,
     * ensuring a new model is created. (Covers loadGame() ELSE branch)
     */
    @Test
    void constructor_NoSaveFile_CreatesNewModel() {
        // File does not exist (handled by cleanUp)
        CardController controller = new CardController();
        CardGameModel model = controller.getModel();

        // Model should be a new, clean game state
        assertNotNull(model);
        assertTrue(model.getPlayerCards().isEmpty());
    }

    /**Tests loadGame() when a valid save file exists. (Covers loadGame() TRY branch)
     */
    @Test
    void loadGame_FileExists_LoadsModel() throws Exception {
        // Create a distinct model state and save it to the file.
        CardGameModel originalModel = new CardGameModel();
        originalModel.getPlayerCards().add(10); // Set a known value
        
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            out.writeObject(originalModel);
        }

        // Create a new controller, which triggers loadGame()
        CardController controller = new CardController();
        CardGameModel loadedModel = controller.getModel();

        // The loaded model must have the saved state
        assertNotNull(loadedModel);
        assertEquals(1, loadedModel.getPlayerCards().size());
        assertEquals(10, loadedModel.getPlayerValue());
    }

    /** * Tests loadGame() when a file exists but is corrupted, forcing the catch block.
     */
    @Test
    void loadGame_FileCorrupted_CreatesNewModel() throws Exception {
        // Create a file with invalid content 
        try (FileWriter writer = new FileWriter(SAVE_FILE)) {
            writer.write("Corrupted Data");
        }

        // Create controller, triggering loadGame() (will hit the catch block)
        CardController controller = new CardController();
        CardGameModel model = controller.getModel();

        // A new model must be created.
        assertNotNull(model);
        assertTrue(model.getPlayerCards().isEmpty());
    }


    /** * Tests the successful execution of saveGame() when the game is not over.
     */
    @Test
    void saveGame_GameNotOver_CreatesFile() {
        CardController controller = new CardController();
        controller.newGame(); // Start a new game, ensuring it's not over
        
        // Ensure no save exists initially
        assertFalse(new File(SAVE_FILE).exists());

        controller.saveGame();

        assertTrue(new File(SAVE_FILE).exists(), "Save file must be created.");
    }

    /**Tests the guard clause for saveGame() when the game is over.
     */
    @Test
    void saveGame_GameOver_DeletesFileAndReturns() throws Exception {
        // Create a save file to make sure deleteSave has a target
        new File(SAVE_FILE).createNewFile();
        assertTrue(new File(SAVE_FILE).exists());

        CardController controller = new CardController();


        // Call saveGame() (which should detect isGameOver() == true)
        controller.saveGame(); 

        // The file should be deleted.
        assertFalse(new File(SAVE_FILE).exists(), "File should be deleted when game is over.");
    }

    /**Tests the failure of saveGame() due to an IOException. (Covers saveGame() CATCH branch)
     */
    @Test
    void saveGame_Fails_TriggersCatchBlock() {
    	// this one also tooking freaking forever to figure out,
    	// but never the less I digress... :P 
        String originalUserDir = System.getProperty("user.dir");
        
        // Relies on the system property being used and the OS failing the I/O.
        System.setProperty("user.dir", "/invalid/restricted/path/to/fail/save");
        
        java.io.ByteArrayOutputStream errContent = new java.io.ByteArrayOutputStream();
        System.setErr(new java.io.PrintStream(errContent));

        try {
            CardController controller = new CardController();
            controller.newGame();
            
            // Call saveGame()
            controller.saveGame();

            // The error message should have been printed to System.err
            String output = errContent.toString();
            assertTrue(output.contains("Could not save Battleship game:"), 
                "System.err should contain the IOException message.");

        } finally {
            //Restore original system properties and streams
            System.setProperty("user.dir", originalUserDir);
            System.setErr(System.err); // Restore original System.err
        }
    }

    /**Tests deleteSave() when a file exists and when it does not (covering both branches).
     */
    @Test
    void deleteSave_Works() throws Exception {
        CardController controller = new CardController();
        
        // Create a file
        new File(SAVE_FILE).createNewFile();
        assertTrue(new File(SAVE_FILE).exists());

        // Delete file (covers file.exists() == true)
        controller.deleteSave();
        assertFalse(new File(SAVE_FILE).exists());

        // Delete again (covers file.exists() == false)
        controller.deleteSave();
        assertFalse(new File(SAVE_FILE).exists());
    }

    /**Tests the newGame() method, ensuring it calls model.newGame() and deletes the save.
     */
    @Test
    void newGame_ResetsModelAndDeletesSave() throws Exception {
        CardController controller = new CardController();
        
        // Create a file and put the model into a non-default state
        new File(SAVE_FILE).createNewFile();
        CardGameModel modelBefore = controller.getModel();
        modelBefore.getPlayerCards().add(10); // Change state
        
        // Call newGame()
        controller.newGame();
        
        // File is deleted
        assertFalse(new File(SAVE_FILE).exists());
        
        //Model is reset 
        CardGameModel modelAfter = controller.getModel();
        assertNotEquals(10, modelAfter.getPlayerValue(), "Model state should be reset after newGame.");
        assertTrue(modelAfter.getPlayerCards().size() > 0, "New game should have cards.");
    }

    /**Tests hit() and stand() delegation. We verify the controller has the model 
     * instance by checking for null.
     */
    @Test
    void actionMethods_DelegateToModel() {
        CardController controller = new CardController();
        
        // Makes sure hit() and stand() occur without throwing a NullPointerException
        assertDoesNotThrow(() -> controller.hit(), "Hit should delegate without error.");
        assertDoesNotThrow(() -> controller.stand(), "Stand should delegate without error.");
        assertNotNull(controller.getModel(), "Controller must have a model instance.");
    }
}