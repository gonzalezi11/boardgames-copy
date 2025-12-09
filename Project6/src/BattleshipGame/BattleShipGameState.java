package BattleshipGame;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Path;

/**
 * Represents the state of a Battleship game, including player boards and game status.
 * @author Caden Kim 
 */
public class BattleShipGameState implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String SAVE_NAME = "battleship_save.dat";

    private final BattleShipBoard[] boards;
    private int currentPlayer;
    private boolean gameOver;
    private Integer winner;
    
    /**
	 * Initializes a new Battleship game state with two empty boards.
	 */
    public BattleShipGameState() {
        boards = new BattleShipBoard[] { new BattleShipBoard(10), new BattleShipBoard(10) };
        newGame();
    }
    
    /**
	 * Starts a new game by resetting boards and game status.
	 */
    public void newGame() {
        resetBoards();
        currentPlayer = 0;
        gameOver = false;
        winner = null;
        deleteSave();
    }
    
    // Getters
    public int getCurrentPlayer() {
        return currentPlayer;
    }
    
    public BattleShipBoard getBoard(int index) {
        return boards[index];
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public Integer getWinner() {
        return winner;
    }

    public boolean hasSave() {
        return getSaveFile().toFile().exists();
    }
    
    /**
     * Fires a shot at the opponent's board.
     * @param row
     * @param col
     * @return
     */
    public BattleShipBoard.ShotResult fire(int row, int col) {
        if (gameOver) {
            return BattleShipBoard.ShotResult.ALREADY_TRIED;
        }

        int opponent = opponentOf(currentPlayer);
        BattleShipBoard target = boards[opponent];

        BattleShipBoard.ShotResult result = target.shoot(row, col);

        if (result == BattleShipBoard.ShotResult.ALREADY_TRIED) {
            return result;
        }

        if (target.allSunk()) {
            gameOver = true;
            winner = currentPlayer;
            deleteSave();
            return result;
        }

        currentPlayer = opponent;
        return result;
    }
    
    /**
	 * Saves the current game state to a file.
	 */
    public void save() {
        if (gameOver) {
            deleteSave();
            return;
        }

        try (ObjectOutputStream out =
                new ObjectOutputStream(new FileOutputStream(getSaveFile().toFile()))) {
            out.writeObject(this);
        } catch (IOException e) {
            System.err.println("Could not save Battleship game: " + e.getMessage());
        }
    }
	/**
	 * loads the game state from a file.
	 * @return
	 */
    public static BattleShipGameState load() {
        File file = getSaveFile().toFile();

        if (!file.exists()) {
            return new BattleShipGameState();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (obj instanceof BattleShipGameState) {
                return (BattleShipGameState) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load Battleship game: " + e.getMessage());
        }

        file.delete();
        return new BattleShipGameState();
    }
    
    /**
     * Deletes the saved game file.
     */
    public void deleteSave() {
        File file = getSaveFile().toFile();
        if (file.exists()) {
            file.delete();
        }
    }
    /**
     * Resets both player boards to an empty state.
     */
    private void resetBoards() {
        for (BattleShipBoard board : boards) {
            board.clearBoard();
        }
    }
    
    // Returns the opponent player's index
    private int opponentOf(int player) {
        return (player + 1) % 2;
    }
    
    // Gets the path to the save file in the user's home directory
    private static Path getSaveFile() {
        String userHome = System.getProperty("user.home");
        if (userHome == null || userHome.isBlank()) {
            return Path.of(SAVE_NAME);
        }
        return Path.of(userHome, SAVE_NAME);
    }
}
