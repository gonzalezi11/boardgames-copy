package BattleshipGame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BattleShipBoard {

    private final int size;
    public final char[][] grid; // W water, S ship, H hit, M miss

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
        for (int i = 0; i < ship.getLength(); i++) {
            int r;
            int c;

            if (ship.isHorizontal()) {
                r = ship.getStartRow();
                c = ship.getStartCol() + i;
            } else {
                r = ship.getStartRow() + i;
                c = ship.getStartCol();
            }

            if (r < 0 || r >= size || c < 0 || c >= size) {
                return false;
            }
            if (grid[r][c] == 'S') {
                return false;
            }
        }

        // place it
        for (int i = 0; i < ship.getLength(); i++) {
            int r;
            int c;

            if (ship.isHorizontal()) {
                r = ship.getStartRow();
                c = ship.getStartCol() + i;
            } else {
                r = ship.getStartRow() + i;
                c = ship.getStartCol();
            }

            grid[r][c] = 'S';
        }

        ships.add(ship);
        return true;
    }

    public void randomizeFleet() {
        clearBoard();

        int[] lengths = {2, 3, 3, 4, 5};

        for (int length : lengths) {
            boolean placed = false;

            for (int tries = 0; tries < 200 && !placed; tries++) {
                boolean horizontal = rng.nextBoolean();

                int startRow;
                int startCol;

                if (horizontal) {
                    startRow = rng.nextInt(size);
                    startCol = rng.nextInt(size - length + 1);
                } else {
                    startRow = rng.nextInt(size - length + 1);
                    startCol = rng.nextInt(size);
                }

                Ship ship = new Ship(startRow, startCol, length, horizontal);
                placed = placeShip(ship);
            }
        }
    }

    public ShotResult shoot(int row, int col) {
        char cell = grid[row][col];

        if (cell == 'H' || cell == 'M') {
            return ShotResult.ALREADY_TRIED;
        }

        if (cell == 'S') {
            grid[row][col] = 'H';

            for (Ship s : ships) {
                if (s.registerHit(row, col)) {
                    if (s.isSunk()) {
                        return ShotResult.SUNK;
                    } else {
                        return ShotResult.HIT;
                    }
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

    public enum ShotResult {
        HIT, MISS, SUNK, ALREADY_TRIED
    }
}
