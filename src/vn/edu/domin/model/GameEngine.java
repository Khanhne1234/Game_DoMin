package vn.edu.domin.model;

import java.util.Random;
import java.util.function.LongSupplier;

public final class GameEngine {
    public enum State {
        READY,
        RUNNING,
        WON,
        LOST
    }

    private final Board board;
    private final Random random;
    private final LongSupplier clock;
    private State state = State.READY;
    private long startNanos, elapsedNanos;

    public GameEngine(Difficulty difficulty) {
        this(
                new Board(difficulty.rows(), difficulty.columns(), difficulty.mines()),
                new Random(),
                System::nanoTime);
    }

    GameEngine(Board board, Random random, LongSupplier clock) {
        this.board = board;
        this.random = random;
        this.clock = clock;
    }

    public void open(int row, int column) {
        if (isFinished()) return;
        Cell cell = board.cell(row, column);
        if (cell.isFlagged() || cell.isRevealed()) return;
        if (state == State.READY) {
            board.placeMines(row, column, random);
            startNanos = clock.getAsLong();
            state = State.RUNNING;
        }
        if (board.open(row, column)) finish(State.LOST);
        else if (board.allSafeRevealed()) finish(State.WON);
    }

    private void finish(State result) {
        elapsedNanos = Math.max(0, clock.getAsLong() - startNanos);
        state = result;
    }

    public void toggleFlag(int row, int column) {
        if (!isFinished()) board.toggleFlag(row, column);
    }

    public long elapsedMillis() {
        return (state == State.READY
                        ? 0
                        : isFinished() ? elapsedNanos : Math.max(0, clock.getAsLong() - startNanos))
                / 1_000_000;
    }

    public boolean isFinished() {
        return state == State.WON || state == State.LOST;
    }

    public State state() {
        return state;
    }

    public Board board() {
        return board;
    }
}
