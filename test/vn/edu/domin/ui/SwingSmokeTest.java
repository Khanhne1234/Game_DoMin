package vn.edu.domin.ui;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import org.junit.jupiter.api.Test;

import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.model.Difficulty;
import vn.edu.domin.model.GameEngine;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

/** Kiểm tra wiring Swing bằng cửa sổ ẩn; không gọi CSDL, không mở dialog chặn. */
class SwingSmokeTest {
    @Test
    void registrationRemainsUsableInCompactWindowAndPasswordVisibilityCanBeRestored()
            throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Cần desktop để kiểm tra bố cục Swing.");
        SwingUtilities.invokeAndWait(
                () -> {
                    UiTheme.install();
                    AuthFrame auth = new AuthFrame(new DatabaseConnection());
                    try {
                        auth.pack();
                        auth.setSize(new Dimension(920, 650));
                        JTabbedPane tabs =
                                descendants(auth).stream()
                                        .filter(JTabbedPane.class::isInstance)
                                        .map(JTabbedPane.class::cast)
                                        .findFirst()
                                        .orElseThrow();
                        tabs.setSelectedIndex(1);
                        auth.validate();
                        JPasswordField confirm =
                                (JPasswordField)
                                        descendants(auth).stream()
                                                .filter(c -> "register.confirm".equals(c.getName()))
                                                .findFirst()
                                                .orElseThrow();
                        JPasswordField password =
                                (JPasswordField)
                                        descendants(auth).stream()
                                                .filter(
                                                        c ->
                                                                "register.password"
                                                                        .equals(c.getName()))
                                                .findFirst()
                                                .orElseThrow();
                        JButton submit =
                                buttons(auth).stream()
                                        .filter(
                                                b ->
                                                        "Tạo tài khoản và vào game"
                                                                .equals(b.getText()))
                                        .findFirst()
                                        .orElseThrow();
                        JViewport viewport =
                                (JViewport)
                                        SwingUtilities.getAncestorOfClass(JViewport.class, confirm);
                        Rectangle fieldBounds =
                                SwingUtilities.convertRectangle(
                                        confirm.getParent(),
                                        confirm.getBounds(),
                                        viewport.getView());
                        Rectangle submitBounds =
                                SwingUtilities.convertRectangle(
                                        submit.getParent(),
                                        submit.getBounds(),
                                        auth.getContentPane());
                        Rectangle viewportBounds =
                                SwingUtilities.convertRectangle(
                                        viewport.getParent(),
                                        viewport.getBounds(),
                                        auth.getContentPane());
                        assertTrue(confirm.getHeight() >= 30);
                        assertTrue(
                                submitBounds.y >= viewportBounds.y + viewportBounds.height,
                                "Nút đăng ký phải nằm dưới vùng nhập liệu và luôn hiện.");
                        assertTrue(
                                viewport.getView().getHeight()
                                        >= fieldBounds.y + fieldBounds.height,
                                "Có thể cuộn đến trường xác nhận trong cửa sổ thấp.");
                        assertTrue(
                                submitBounds.y + submitBounds.height
                                        <= auth.getContentPane().getHeight());
                        assertSame(submit, auth.getRootPane().getDefaultButton());
                        JCheckBox show =
                                descendants((Container) tabs.getSelectedComponent()).stream()
                                        .filter(JCheckBox.class::isInstance)
                                        .map(JCheckBox.class::cast)
                                        .findFirst()
                                        .orElseThrow();
                        assertNotEquals(0, password.getEchoChar());
                        show.doClick(0);
                        assertEquals(0, password.getEchoChar());
                        assertEquals(0, confirm.getEchoChar());
                        show.doClick(0);
                        assertNotEquals(0, password.getEchoChar());
                        assertNotEquals(0, confirm.getEchoChar());
                        tabs.setSelectedIndex(0);
                        assertEquals("Đăng nhập", auth.getRootPane().getDefaultButton().getText());
                    } finally {
                        auth.dispose();
                    }
                });
    }

    @Test
    void guestScreensAndBoardMouseActionsWorkOnEdt() throws Exception {
        assumeFalse(
                GraphicsEnvironment.isHeadless(), "Cần Windows/desktop để khởi tạo cửa sổ Swing.");
        SwingUtilities.invokeAndWait(
                () -> {
                    try {
                        UiTheme.install();
                        DatabaseConnection database = new DatabaseConnection();
                        AuthFrame auth = new AuthFrame(database);
                        assertTrue(auth.getTitle().contains("Đăng nhập"));
                        assertTrue(
                                buttons(auth).stream()
                                        .anyMatch(b -> b.getText().contains("Chơi khách")));
                        MainFrame menu = new MainFrame(database, null);
                        assertFalse(
                                buttons(menu).stream()
                                        .filter(b -> b.getText().startsWith("Lịch sử"))
                                        .findFirst()
                                        .orElseThrow()
                                        .isEnabled());
                        for (Difficulty level : Difficulty.values()) {
                            GameFrame game = new GameFrame(menu, database, null, level);
                            List<JButton> board =
                                    buttons(game).stream()
                                            .filter(
                                                    b ->
                                                            Boolean.TRUE.equals(
                                                                    b.getClientProperty(
                                                                            "domin.cell")))
                                            .toList();
                            assertEquals(level.rows() * level.columns(), board.size());
                            board.get(0)
                                    .dispatchEvent(
                                            new MouseEvent(
                                                    board.get(0),
                                                    MouseEvent.MOUSE_PRESSED,
                                                    System.currentTimeMillis(),
                                                    InputEvent.BUTTON3_DOWN_MASK,
                                                    5,
                                                    5,
                                                    1,
                                                    true,
                                                    MouseEvent.BUTTON3));
                            assertEquals("F", board.get(0).getText());
                            assertTrue(
                                    labels(game).stream()
                                            .anyMatch(l -> l.getText().contains("Sẵn sàng")));
                            // Mở ô có cờ không bắt đầu ván.
                            board.get(0).doClick(0);
                            assertTrue(
                                    labels(game).stream()
                                            .anyMatch(l -> l.getText().contains("Sẵn sàng")));
                            // Gỡ cờ bằng chuột phải, mở bằng action của nút (chuột trái / Space).
                            board.get(0)
                                    .dispatchEvent(
                                            new MouseEvent(
                                                    board.get(0),
                                                    MouseEvent.MOUSE_PRESSED,
                                                    System.currentTimeMillis(),
                                                    InputEvent.BUTTON3_DOWN_MASK,
                                                    5,
                                                    5,
                                                    1,
                                                    true,
                                                    MouseEvent.BUTTON3));
                            board.get(0).doClick(0);
                            assertFalse(board.get(0).isEnabled());
                            assertTrue(
                                    labels(game).stream()
                                            .anyMatch(
                                                    l ->
                                                            l.getText().contains("Đang chơi")
                                                                    || l.getText()
                                                                            .contains(
                                                                                    "BẠN THẮNG")));
                            assertTrue(
                                    labels(game).stream()
                                            .anyMatch(
                                                    l ->
                                                            l.getText()
                                                                    .contains(
                                                                            "không lưu lịch sử")));
                            game.dispose();
                        }
                    } finally {
                        for (Window window : Window.getWindows()) window.dispose();
                    }
                });
    }

    @Test
    void hardBoardKeepsSquareCellsAndScrollsInsideCompactWindow() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(
                () -> {
                    UiTheme.install();
                    GameFrame game =
                            new GameFrame(null, new DatabaseConnection(), null, Difficulty.HARD);
                    try {
                        Dimension intended = game.getSize();
                        game.pack();
                        game.setSize(intended);
                        game.validate();
                        if (GraphicsEnvironment.getLocalGraphicsEnvironment()
                                        .getMaximumWindowBounds()
                                        .height
                                >= 824) {
                            JScrollPane initial =
                                    (JScrollPane)
                                            descendants(game).stream()
                                                    .filter(c -> "game.scroll".equals(c.getName()))
                                                    .findFirst()
                                                    .orElseThrow();
                            assertFalse(
                                    initial.getVerticalScrollBar().isVisible(),
                                    "Màn hình đủ cao phải hiển thị trọn 16 hàng ở kích thước mặc"
                                        + " định.");
                        }
                        game.setSize(660, 520);
                        game.validate();
                        List<JButton> cells =
                                buttons(game).stream()
                                        .filter(
                                                b ->
                                                        Boolean.TRUE.equals(
                                                                b.getClientProperty("domin.cell")))
                                        .toList();
                        assertEquals(256, cells.size());
                        for (JButton cell : cells) {
                            assertEquals(
                                    30, cell.getWidth(), "Cửa sổ nhỏ không được co chiều rộng ô.");
                            assertEquals(
                                    cell.getWidth(), cell.getHeight(), "Ô cờ phải luôn vuông.");
                        }
                        JScrollPane scroll =
                                (JScrollPane)
                                        descendants(game).stream()
                                                .filter(c -> "game.scroll".equals(c.getName()))
                                                .findFirst()
                                                .orElseThrow();
                        assertTrue(scroll.getVerticalScrollBar().isVisible());
                        assertTrue(
                                scroll.getViewport().getViewSize().height
                                        > scroll.getViewport().getHeight());
                        JButton replay =
                                buttons(game).stream()
                                        .filter(b -> "game.replay".equals(b.getName()))
                                        .findFirst()
                                        .orElseThrow();
                        assertTrue(replay.getHeight() >= 30);
                        assertTrue(replay.getWidth() >= replay.getPreferredSize().width);
                    } finally {
                        game.dispose();
                    }
                });
    }

    @Test
    void remainingMinesEndStatesAndReplayFollowTheEngine() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(
                () -> {
                    UiTheme.install();
                    GameFrame game =
                            new GameFrame(null, new DatabaseConnection(), null, Difficulty.EASY);
                    try {
                        List<JButton> cells =
                                buttons(game).stream()
                                        .filter(
                                                b ->
                                                        Boolean.TRUE.equals(
                                                                b.getClientProperty("domin.cell")))
                                        .toList();
                        JLabel remaining =
                                labels(game).stream()
                                        .filter(l -> "game.remaining".equals(l.getName()))
                                        .findFirst()
                                        .orElseThrow();
                        JLabel state =
                                labels(game).stream()
                                        .filter(l -> "game.state".equals(l.getName()))
                                        .findFirst()
                                        .orElseThrow();
                        JButton replay =
                                buttons(game).stream()
                                        .filter(b -> "game.replay".equals(b.getName()))
                                        .findFirst()
                                        .orElseThrow();
                        JButton first = cells.get(0);
                        first.dispatchEvent(
                                new MouseEvent(
                                        first,
                                        MouseEvent.MOUSE_PRESSED,
                                        System.currentTimeMillis(),
                                        InputEvent.BUTTON3_DOWN_MASK,
                                        5,
                                        5,
                                        1,
                                        true,
                                        MouseEvent.BUTTON3));
                        assertEquals("009", remaining.getText());
                        replay.doClick(0);
                        assertEquals("010", remaining.getText());
                        first.doClick(0);
                        var field = GameFrame.class.getDeclaredField("engine");
                        field.setAccessible(true);
                        GameEngine engine = (GameEngine) field.get(game);
                        for (int r = 0; r < 9 && !engine.isFinished(); r++)
                            for (int c = 0; c < 9 && !engine.isFinished(); c++)
                                if (!engine.board().cell(r, c).isMine())
                                    cells.get(r * 9 + c).doClick(0);
                        assertEquals(GameEngine.State.WON, engine.state());
                        assertTrue(state.getText().contains("BẠN THẮNG"));
                        assertTrue(cells.stream().noneMatch(JButton::isEnabled));
                        replay.doClick(0);
                        assertTrue(state.getText().contains("Sẵn sàng"));
                        assertTrue(cells.stream().allMatch(JButton::isEnabled));
                        first.doClick(0);
                        engine = (GameEngine) field.get(game);
                        for (int r = 0; r < 9 && !engine.isFinished(); r++)
                            for (int c = 0; c < 9 && !engine.isFinished(); c++)
                                if (engine.board().cell(r, c).isMine())
                                    cells.get(r * 9 + c).doClick(0);
                        assertEquals(GameEngine.State.LOST, engine.state());
                        assertTrue(state.getText().contains("BẠN THUA"));
                        assertTrue(cells.stream().anyMatch(b -> "*".equals(b.getText())));
                        assertTrue(cells.stream().noneMatch(JButton::isEnabled));
                    } catch (ReflectiveOperationException ex) {
                        throw new AssertionError(ex);
                    } finally {
                        game.dispose();
                    }
                });
    }

    private List<Component> descendants(Container parent) {
        List<Component> result = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            result.add(child);
            if (child instanceof Container container) result.addAll(descendants(container));
        }
        return result;
    }

    private List<JButton> buttons(Container parent) {
        return descendants(parent).stream()
                .filter(JButton.class::isInstance)
                .map(JButton.class::cast)
                .toList();
    }

    private List<JLabel> labels(Container parent) {
        return descendants(parent).stream()
                .filter(JLabel.class::isInstance)
                .map(JLabel.class::cast)
                .filter(label -> label.getText() != null)
                .toList();
    }
}
