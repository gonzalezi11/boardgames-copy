package BattleshipGame;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a Battleship game board and manages ship placement.
 * @author Caden Kim 
 */
public class BattleShipBoard implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int[] DEFAULT_SHIP_LENGTHS = {2, 3, 3, 4, 5};

    private final int size;
    private final char[][] grid; // W water, S ship, H hit, M miss
    private final List<Ship> ships = new ArrayList<>();
    private final Random rng = new Random();

    public int[] getDefaultShipLengths() {
        return DEFAULT_SHIP_LENGTHS;
    }

    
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
    
    /**
     * Convenience method to create and place a ship using raw parameters.
     *
     * @param startRow starting row
     * @param startCol starting column
     * @param length ship length
     * @param horizontal true if horizontal, false if vertical
     * @return true if the ship was placed successfully, false otherwise
     */
    public boolean placeShip(int startRow, int startCol, int length, boolean horizontal) {
        return placeShip(new Ship(startRow, startCol, length, horizontal));
    }

    /**
     * Places an entire fleet onto the board.
     * If any ship fails to place, the board is restored to empty
     * (so you don't end up with a half-placed fleet).
     *
     * @param fleet list of ships to place
     * @return true if all ships were placed, false otherwise
     */
    public boolean placeFleet(List<Ship> fleet) {
        clearBoard();

        for (Ship s : fleet) {
            if (!placeShip(s)) {
                clearBoard(); // fail safe
                return false;
            }
        }

        return true;
    }

    /**
     * Places the default Battleship fleet using the standard lengths.
     * The caller provides one placement per default ship length.
     *
     * @param placements a list of Ship objects matching the default lengths
     * @return true if the entire default fleet was placed, false otherwise
     */
    public boolean placeDefaultFleet(List<Ship> placements) {
        if (placements == null || placements.size() != DEFAULT_SHIP_LENGTHS.length) {
            return false;
        }

        // ensure lengths line up with defaults
        for (int i = 0; i < DEFAULT_SHIP_LENGTHS.length; i++) {
            if (placements.get(i).getLength() != DEFAULT_SHIP_LENGTHS[i]) {
                return false;
            }
        }

        return placeFleet(placements);
    }

    /**
	 * Attempts to place a ship on the board.
	 *
	 * @param ship the ship to place
	 * @return true if placed successfully, false otherwise
	 */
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
    
    /**
	 * Randomly places the default fleet on the board.
	 * Clears any existing ships first.
	 */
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
    /**
	 * Marks the ship's position on the grid.
	 * @param ship the ship to mark
	 */
    private void markShipOnBoard(Ship ship) {
        for (int i = 0; i < ship.getLength(); i++) {
            int r = ship.isHorizontal() ? ship.getStartRow() : ship.getStartRow() + i;
            int c = ship.isHorizontal() ? ship.getStartCol() + i : ship.getStartCol();
            grid[r][c] = 'S';
        }
    }
    
    /**
	 * Shoots at the specified cell on the board.	
	 * @param row the row to shoot at
	 * @param col the column to shoot at
	 */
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
    
    /**
	 * Checks if all ships on the board are sunk.
	 * @return true if all ships are sunk, false otherwise
	 **/
    public boolean allSunk() {
        for (Ship s : ships) {
            if (!s.isSunk()) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * @param row
     * @param col
     * @return
     */
    private boolean inBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }
    
    /**
     * Possible results of a shot fired at the board.
     */
    public enum ShotResult {
        HIT, MISS, SUNK, ALREADY_TRIED
    }
}
