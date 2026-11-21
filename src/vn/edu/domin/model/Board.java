package vn.edu.domin.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Board {
    private final int rows, columns, mineCount;
    private final Cell[][] cells;
    private boolean placed;
    private int revealedSafe, flags;

    public Board(int rows, int columns, int mineCount) {
        if (rows < 1 || columns < 1 || mineCount < 1 || mineCount >= (long) rows * columns)
            throw new IllegalArgumentException("Kích thước hoặc số mìn không hợp lệ.");
        this.rows = rows;
        this.columns = columns;
        this.mineCount = mineCount;
        cells = new Cell[rows][columns];
        for (int r = 0; r < rows; r++) for (int c = 0; c < columns; c++) cells[r][c] = new Cell();
    }

    void placeMines(int safeRow, int safeColumn, Random random) {
        if (placed) return;
        List<Integer> candidates = new ArrayList<>();
        for (int i = 0; i < rows * columns; i++)
            if (i != safeRow * columns + safeColumn) candidates.add(i);
        Collections.shuffle(candidates, random);
        for (int i = 0; i < mineCount; i++) {
            int index = candidates.get(i);
            cells[index / columns][index % columns].mine = true;
        }
        calculateNumbers();
        placed = true;
    }

    private void calculateNumbers() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < columns; c++) {
                int count = 0;
                for (int dr = -1; dr <= 1; dr++)
                    for (int dc = -1; dc <= 1; dc++)
                        if ((dr != 0 || dc != 0)
                                && inside(r + dr, c + dc)
                                && cells[r + dr][c + dc].mine) count++;
                cells[r][c].adjacentMines = count;
            }
    }

    // Fixture chỉ dùng trong kiểm thử cùng package; không công khai API thay đổi mìn.
    static Board withMines(int rows, int columns, int[][] positions) {
        Board board = new Board(rows, columns, positions.length);
        for (int[] p : positions) board.cells[p[0]][p[1]].mine = true;
        board.calculateNumbers();
        board.placed = true;
        return board;
    }

    boolean open(int row, int column) {
        Cell first = cell(row, column);
        if (first.revealed || first.flagged) return false;
        if (first.mine) {
            first.revealed = true;
            return true;
        }
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        revealSafe(row, column, queue);
        while (!queue.isEmpty()) {
            int index = queue.removeFirst(), r = index / columns, c = index % columns;
            for (int dr = -1; dr <= 1; dr++)
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = r + dr, nc = c + dc;
                    if (inside(nr, nc)) {
                        Cell next = cells[nr][nc];
                        if (!next.revealed && !next.flagged && !next.mine)
                            revealSafe(nr, nc, queue);
                    }
                }
        }
        return false;
    }

    private void revealSafe(int row, int column, ArrayDeque<Integer> queue) {
        Cell cell = cells[row][column];
        cell.revealed = true;
        revealedSafe++;
        if (cell.adjacentMines == 0) queue.addLast(row * columns + column);
    }

    void toggleFlag(int row, int column) {
        Cell cell = cell(row, column);
        if (cell.revealed) return;
        if (!cell.flagged && flags == mineCount) return;
        cell.flagged = !cell.flagged;
        flags += cell.flagged ? 1 : -1;
    }

    public Cell cell(int row, int column) {
        if (!inside(row, column)) throw new IndexOutOfBoundsException("Ô nằm ngoài bàn chơi.");
        return cells[row][column];
    }

    private boolean inside(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    public int rows() {
        return rows;
    }

    public int columns() {
        return columns;
    }

    public int mineCount() {
        return mineCount;
    }

    public int flags() {
        return flags;
    }

    boolean isPlaced() {
        return placed;
    }

    boolean allSafeRevealed() {
        return revealedSafe == rows * columns - mineCount;
    }
}
