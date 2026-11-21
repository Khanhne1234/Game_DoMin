package vn.edu.domin.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

class GameEngineTest {
    private GameEngine engine(Board board) {
        return new GameEngine(board, new Random(42), System::nanoTime);
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void firstClickIsSafeAtEveryPositionAndMineCountIsExact(Difficulty level) {
        for (int r = 0; r < level.rows(); r++)
            for (int c = 0; c < level.columns(); c++) {
                for (int seed = 0; seed < 5; seed++) {
                    GameEngine game =
                            new GameEngine(
                                    new Board(level.rows(), level.columns(), level.mines()),
                                    new Random(seed),
                                    () -> 0L);
                    game.open(r, c);
                    assertFalse(game.board().cell(r, c).isMine());
                    assertTrue(game.board().cell(r, c).isRevealed());
                    assertNotEquals(GameEngine.State.LOST, game.state());
                    int mines = 0;
                    for (int y = 0; y < level.rows(); y++)
                        for (int x = 0; x < level.columns(); x++)
                            if (game.board().cell(y, x).isMine()) mines++;
                    assertEquals(level.mines(), mines);
                }
            }
    }

    @Test
    void cornerEdgeAndCenterNumbersAreCorrect() {
        Board board = Board.withMines(3, 3, new int[][] {{0, 1}, {1, 0}, {2, 2}});
        assertEquals(2, board.cell(0, 0).adjacentMines());
        assertEquals(1, board.cell(0, 2).adjacentMines());
        assertEquals(3, board.cell(1, 1).adjacentMines());
        assertEquals(2, board.cell(2, 1).adjacentMines());
        assertEquals(0, board.cell(2, 2).adjacentMines());
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void allNumbersMatchIndependentNeighborCount(Difficulty level) {
        GameEngine game =
                new GameEngine(
                        new Board(level.rows(), level.columns(), level.mines()),
                        new Random(782),
                        () -> 0L);
        game.open(0, 0);
        Board b = game.board();
        for (int r = 0; r < b.rows(); r++)
            for (int c = 0; c < b.columns(); c++) {
                int expected = 0;
                for (int y = Math.max(0, r - 1); y <= Math.min(b.rows() - 1, r + 1); y++)
                    for (int x = Math.max(0, c - 1); x <= Math.min(b.columns() - 1, c + 1); x++)
                        if ((y != r || x != c) && b.cell(y, x).isMine()) expected++;
                assertEquals(expected, b.cell(r, c).adjacentMines(), "Ô " + r + "," + c);
            }
    }

    @Test
    void floodFillRevealsAllReachableSafeCellsAndWinsWithoutFlags() {
        GameEngine game = engine(Board.withMines(5, 5, new int[][] {{0, 0}}));
        game.open(4, 4);
        assertEquals(GameEngine.State.WON, game.state());
        assertEquals(0, game.board().flags());
        for (int r = 0; r < 5; r++)
            for (int c = 0; c < 5; c++)
                assertEquals(r != 0 || c != 0, game.board().cell(r, c).isRevealed());
    }

    @Test
    void floodFillDoesNotOpenFlaggedCellUntilUnflagged() {
        GameEngine game = engine(Board.withMines(5, 5, new int[][] {{0, 0}}));
        game.toggleFlag(4, 3);
        game.open(4, 4);
        assertFalse(game.board().cell(4, 3).isRevealed());
        assertEquals(GameEngine.State.RUNNING, game.state());
        game.toggleFlag(4, 3);
        game.open(4, 3);
        assertEquals(GameEngine.State.WON, game.state());
    }

    @Test
    void floodFillStopsAtNumberBoundaryAndDoesNotCrossMineBarrier() {
        GameEngine game =
                engine(Board.withMines(5, 5, new int[][] {{2, 0}, {2, 1}, {2, 2}, {2, 3}, {2, 4}}));
        game.open(0, 0);
        for (int r = 0; r < 5; r++)
            for (int c = 0; c < 5; c++) assertEquals(r < 2, game.board().cell(r, c).isRevealed());
        assertEquals(GameEngine.State.RUNNING, game.state());
    }

    @Test
    void flagsCanBePlacedRemovedAndCannotExceedMineCount() {
        GameEngine game = engine(new Board(3, 3, 1));
        game.toggleFlag(0, 0);
        assertEquals(1, game.board().flags());
        assertTrue(game.board().cell(0, 0).isFlagged());
        game.toggleFlag(0, 1);
        assertFalse(game.board().cell(0, 1).isFlagged());
        game.open(0, 0);
        assertEquals(GameEngine.State.READY, game.state());
        assertFalse(game.board().isPlaced());
        game.toggleFlag(0, 0);
        assertEquals(0, game.board().flags());
        game.open(0, 0);
        game.toggleFlag(0, 0);
        assertFalse(game.board().cell(0, 0).isFlagged());
    }

    @Test
    void correctFlagsAloneDoNotWin() {
        GameEngine game = engine(Board.withMines(3, 3, new int[][] {{0, 0}}));
        game.toggleFlag(0, 0);
        assertEquals(GameEngine.State.READY, game.state());
        game.open(0, 1);
        assertEquals(GameEngine.State.RUNNING, game.state());
    }

    @Test
    void mineCausesLossAndTerminalBoardCannotBeChanged() {
        GameEngine game = engine(Board.withMines(3, 3, new int[][] {{0, 0}}));
        game.open(0, 1);
        game.open(0, 0);
        assertEquals(GameEngine.State.LOST, game.state());
        assertTrue(game.board().cell(0, 0).isRevealed());
        game.toggleFlag(2, 2);
        game.open(2, 2);
        assertFalse(game.board().cell(2, 2).isFlagged());
        assertFalse(game.board().cell(2, 2).isRevealed());
    }

    @Test
    void wonGameAlsoRejectsFurtherActions() {
        GameEngine game = engine(Board.withMines(3, 3, new int[][] {{0, 0}}));
        game.open(2, 2);
        game.open(0, 0);
        game.toggleFlag(0, 0);
        assertEquals(GameEngine.State.WON, game.state());
        assertFalse(game.board().cell(0, 0).isRevealed());
        assertEquals(0, game.board().flags());
    }

    @Test
    void timerStartsOnlyOnValidOpenAndFreezesAfterLoss() {
        AtomicLong clock = new AtomicLong(10_000_000_000L);
        GameEngine game =
                new GameEngine(
                        Board.withMines(3, 3, new int[][] {{0, 0}}), new Random(0), clock::get);
        game.toggleFlag(2, 2);
        clock.addAndGet(2_000_000_000L);
        game.open(2, 2);
        assertEquals(0, game.elapsedMillis());
        game.open(0, 1);
        assertEquals(0, game.elapsedMillis());
        clock.addAndGet(1_234_000_000L);
        assertEquals(1234, game.elapsedMillis());
        game.open(0, 1);
        assertEquals(1234, game.elapsedMillis()); // Mở lại không đặt lại đồng hồ.
        game.open(0, 0);
        clock.addAndGet(9_000_000_000L);
        assertEquals(1234, game.elapsedMillis());
    }

    @Test
    void timerFreezesAfterWin() {
        AtomicLong clock = new AtomicLong();
        GameEngine game =
                new GameEngine(
                        Board.withMines(3, 3, new int[][] {{0, 0}}), new Random(0), clock::get);
        game.open(0, 1);
        clock.addAndGet(2_555_000_000L);
        game.open(2, 2);
        assertEquals(GameEngine.State.WON, game.state());
        clock.addAndGet(1_000_000_000L);
        assertEquals(2555, game.elapsedMillis());
    }

    @Test
    void invalidBoardAndCoordinatesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 9, 1));
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3, 9));
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> new Board(3, 3, 1).cell(-1, 0));
    }
}
