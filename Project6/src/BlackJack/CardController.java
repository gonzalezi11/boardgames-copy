package BlackJack;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Controller for the Card Game that handles saving and loading the game.
 * @author Shri Karthikeyan
 */
public class CardController {
    
    /**
     * File name for saving game data.
     */
    private String saveFile = "card_save.dat";
    
    /**
     * The game model.
     */
    private CardGameModel model;
    
    /**
     * Creates a new controller and loads any saved game.
     */
    public CardController() {
        loadGame();
    }
    
    /**
     * Saves the current game to a file.
     * Deletes the save file if the game is over.
     */
    public void saveGame() {
        if (model.isGameOver()) {
            deleteSave();
            return;
        }
        
        try {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(saveFile));
            out.writeObject(model);
            out.close();
        } catch (Exception e) {
        }
    }
    
    /**
     * Deletes the save file.
     */
    public void deleteSave() {
        File file = new File(saveFile);
        if (file.exists()) {
            file.delete();
        }
    }
    
    /**
     * Loads a saved game from file, or creates a new game if no save exists.
     */
    private void loadGame() {
        File file = new File(saveFile);
        
        if (file.exists()) {
            try {
                ObjectInputStream in = new ObjectInputStream(new FileInputStream(saveFile));
                model = (CardGameModel) in.readObject();
                in.close();
            } catch (Exception e) {
                model = new CardGameModel();
            }
        } else {
            model = new CardGameModel();
        }
    }
    
    /**
     * Starts a new game.
     */
    public void newGame() {
        model.newGame();
        deleteSave();
    }
    
    /**
     * Player takes another card.
     */
    public void hit() {
        model.hit();
    }
    
    /**
     * Player ends their turn.
     */
    public void stand() {
        model.stand();
    }
    
    /**
     * Gets the game model.
     * @return the current game model
     */
    public CardGameModel getModel() {
        return model;
    }
}
