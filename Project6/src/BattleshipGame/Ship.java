package BattleshipGame;

import java.io.Serializable;

public class Ship implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int startRow;
    private final int startCol;
    private final int length;
    private final boolean horizontal;
    private final boolean[] hits;

    public Ship(int startRow, int startCol, int length, boolean horizontal) {
        this.startRow = startRow;
        this.startCol = startCol;
        this.length = length;
        this.horizontal = horizontal;
        this.hits = new boolean[length];
    }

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
            return row == startRow && col >= startCol && col < startCol + length;
        } else {
            return col == startCol && row >= startRow && row < startRow + length;
        }
    }

    public boolean registerHit(int row, int col) {
        if (!occupies(row, col)) {
            return false;
        }

        int index = horizontal ? (col - startCol) : (row - startRow);
        if (index < 0 || index >= hits.length) {
            return false;
        }

        hits[index] = true;
        return true;
    }

    public boolean isSunk() {
        for (boolean hit : hits) {
            if (!hit) {
                return false;
            }
        }
        return true;
    }
}
