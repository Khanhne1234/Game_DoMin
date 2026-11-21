package vn.edu.domin.model;

/** Trạng thái ô chỉ được thay đổi bởi Board trong cùng package. */
public final class Cell {
    boolean mine, revealed, flagged;
    int adjacentMines;

    public boolean isMine() {
        return mine;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public boolean isFlagged() {
        return flagged;
    }

    public int adjacentMines() {
        return adjacentMines;
    }
}
