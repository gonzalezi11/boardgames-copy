package BattleshipGame;
public class Ship {

    // Fields 
    private int startRow;       // top-most or left-most cell
    private int startCol;
    private int length;         // how many cells long the ship is
    private boolean horizontal; // true = horizontal, false = vertical

    // tracks which segments are hit: hits[i] = true means segment i is hit
    private boolean[] hits;

    // Constructor

    public Ship(int startRow, int startCol, int length, boolean horizontal) {
        this.startRow = startRow;
        this.startCol = startCol;
        this.length = length;
        this.horizontal = horizontal;
        this.hits = new boolean[length];  // all false at the start
    }

    // Getters 
    public int getStartRow() {
        return startRow;
    }

    public int getStartCol() {
        return startCol;
    }

    public int getLength() {
        return length;
    }

    public boolean isHorizontal() {
        return horizontal;
    }


    public boolean occupies(int row, int col) {
        if (horizontal) {
            // same row, column between startCol and startCol + length - 1
            if (row != startRow) {
                return false;
            }
            return col >= startCol && col < startCol + length;
        } else {
            // same column, row between startRow and startRow + length - 1
            if (col != startCol) {
                return false;
            }
            return row >= startRow && row < startRow + length;
        }
    }


    public boolean registerHit(int row, int col) {
        if (!occupies(row, col)) {
            return false;  // not this ship
        }

        // Figure out which segment index this (row, col) corresponds to.
        int index;
        if (horizontal) {
            index = col - startCol;
        } else {
            index = row - startRow;
        }

        // Mark that segment as hit.
        hits[index] = true;
        return true;
    }

    public boolean isSunk() {
        for (int i = 0; i < hits.length; i++) {
            if (!hits[i]) {
                return false;
            }
        }
        return true;
    }
}
