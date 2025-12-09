package BattleshipGame;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Path;

public class BattleShipGameState implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String SAVE_NAME = "battleship_save.dat";

    private final BattleShipBoard[] boards;
    private int currentPlayer;
    private boolean gameOver;
    private Integer winner;

    public BattleShipGameState() {
        boards = new BattleShipBoard[] { new BattleShipBoard(10), new BattleShipBoard(10) };
        newGame();
    }

    public void newGame() {
        resetBoards();
        currentPlayer = 0;
        gameOver = false;
        winner = null;
        deleteSave();
    }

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

    public void deleteSave() {
        File file = getSaveFile().toFile();
        if (file.exists()) {
            file.delete();
        }
    }

    private void resetBoards() {
        for (BattleShipBoard board : boards) {
            board.randomizeFleet();
        }
    }

    private int opponentOf(int player) {
        return (player + 1) % 2;
    }

    private static Path getSaveFile() {
        String userHome = System.getProperty("user.home");
        if (userHome == null || userHome.isBlank()) {
            return Path.of(SAVE_NAME);
        }
        return Path.of(userHome, SAVE_NAME);
    }
}
