package BattleshipGame;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BattleShipBoard implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int[] DEFAULT_SHIP_LENGTHS = {2, 3, 3, 4, 5};

    private final int size;
    private final char[][] grid; // W water, S ship, H hit, M miss
    private final List<Ship> ships = new ArrayList<>();
    private final Random rng = new Random();

    public BattleShipBoard() {
        this(10);
    }

    public BattleShipBoard(int size) {
        this.size = size;
        this.grid = new char[size][size];
        clearBoard();
    }

    public int getSize() {
        return size;
    }

    public char getCell(int row, int col) {
        if (!inBounds(row, col)) {
            return 'W';
        }
        return grid[row][col];
    }

    public List<Ship> getShips() {
        return ships;
    }

    public void clearBoard() {
        ships.clear();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                grid[r][c] = 'W';
            }
        }
    }

    public boolean placeShip(Ship ship) {
        // Validate spaces
        for (int i = 0; i < ship.getLength(); i++) {
            int r = ship.isHorizontal() ? ship.getStartRow() : ship.getStartRow() + i;
            int c = ship.isHorizontal() ? ship.getStartCol() + i : ship.getStartCol();

            if (!inBounds(r, c) || grid[r][c] == 'S') {
                return false;
            }
        }

        // Place it
        markShipOnBoard(ship);
        ships.add(ship);
        return true;
    }

    public void randomizeFleet() {
        clearBoard();

        for (int length : DEFAULT_SHIP_LENGTHS) {
            boolean placed = false;
            int tries = 0;

            while (!placed && tries < 250) {
                boolean horizontal = rng.nextBoolean();

                int startRow = horizontal ? rng.nextInt(size) : rng.nextInt(size - length + 1);
                int startCol = horizontal ? rng.nextInt(size - length + 1) : rng.nextInt(size);

                placed = placeShip(new Ship(startRow, startCol, length, horizontal));
                tries++;
            }

        }
    }

    private void markShipOnBoard(Ship ship) {
        for (int i = 0; i < ship.getLength(); i++) {
            int r = ship.isHorizontal() ? ship.getStartRow() : ship.getStartRow() + i;
            int c = ship.isHorizontal() ? ship.getStartCol() + i : ship.getStartCol();
            grid[r][c] = 'S';
        }
    }

    public ShotResult shoot(int row, int col) {
        if (!inBounds(row, col)) {
            return ShotResult.ALREADY_TRIED;
        }

        char cell = grid[row][col];

        if (cell == 'H' || cell == 'M') {
            return ShotResult.ALREADY_TRIED;
        }

        if (cell == 'S') {
            grid[row][col] = 'H';

            for (Ship s : ships) {
                if (s.registerHit(row, col)) {
                    return s.isSunk() ? ShotResult.SUNK : ShotResult.HIT;
                }
            }

            return ShotResult.HIT;
        }

        grid[row][col] = 'M';
        return ShotResult.MISS;
    }

    public boolean allSunk() {
        for (Ship s : ships) {
            if (!s.isSunk()) {
                return false;
            }
        }
        return true;
    }

    private boolean inBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public enum ShotResult {
        HIT, MISS, SUNK, ALREADY_TRIED
    }
}
