package BlackJack;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// saves and loads card game
public class CardController {
    
    private String saveFile = "card_save.dat";
    private CardGameModel model;
    
    public CardController() {
        loadGame();
    }
    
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
    
    public void deleteSave() {
        File file = new File(saveFile);
        if (file.exists()) {
            file.delete();
        }
    }
    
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
    
    public void newGame() {
        model.newGame();
        deleteSave();
    }
    
    public void hit() {
        model.hit();
    }
    
    public void stand() {
        model.stand();
    }
    
    public CardGameModel getModel() {
        return model;
    }
}