package vn.edu.domin.model;

public enum Difficulty {
    EASY("Dễ", 9, 9, 10),
    MEDIUM("Trung bình", 12, 12, 20),
    HARD("Khó", 16, 16, 40);
    private final String label;
    private final int rows, columns, mines;

    Difficulty(String label, int rows, int columns, int mines) {
        this.label = label;
        this.rows = rows;
        this.columns = columns;
        this.mines = mines;
    }

    public int rows() {
        return rows;
    }

    public int columns() {
        return columns;
    }

    public int mines() {
        return mines;
    }

    @Override
    public String toString() {
        return label;
    }
}
