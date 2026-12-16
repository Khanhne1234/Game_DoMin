package vn.edu.domin.ui;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.model.User;

import java.awt.*;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import javax.swing.*;

/** Kiểm tra vòng đời cửa sổ thật trên EDT; không gửi chuột hệ thống hoặc kết nối CSDL. */
class NavigationTest {
    @TempDir Path temporary;

    @Test
    void guestNavigationClosesPreviousScreenAndRestoresSelectedDifficulty() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(
                () -> {
                    try {
                        UiTheme.install();
                        DatabaseConnection database =
                                new DatabaseConnection(temporary.resolve("missing.properties"));
                        AuthFrame auth = new AuthFrame(database);
                        auth.setVisible(true);
                        descendants(auth).stream()
                                .filter(JButton.class::isInstance)
                                .map(JButton.class::cast)
                                .filter(button -> "auth.guest".equals(button.getName()))
                                .findFirst()
                                .orElseThrow()
                                .doClick(0);
                        assertFalse(auth.isDisplayable(), "Form đăng nhập cũ phải được đóng.");
                        MainFrame menu = visible(MainFrame.class);
                        assertSingleScreen(menu);
                        AbstractButton hard =
                                (AbstractButton)
                                        descendants(menu).stream()
                                                .filter(c -> "difficulty.HARD".equals(c.getName()))
                                                .findFirst()
                                                .orElseThrow();
                        hard.doClick(0);
                        openAndCheck(
                                menu,
                                button(menu, "Bắt đầu chơi"),
                                GameFrame.class,
                                game -> {
                                    assertTrue(game.getTitle().contains("Khó"));
                                    button(game, "Về menu").doClick(0);
                                });
                        assertTrue(hard.isSelected(), "Trở về vẫn giữ cấp độ đã chọn.");
                        button(menu, "Đăng nhập").doClick(0);
                        assertFalse(menu.isDisplayable(), "Menu phải đóng khi về đăng nhập.");
                        AuthFrame nextAuth = visible(AuthFrame.class);
                        assertNotSame(auth, nextAuth);
                        assertSingleScreen(nextAuth);
                    } finally {
                        closeScreens();
                    }
                });
    }

    @Test
    void historyAndRankingReturnToMenuViaCloseButtonAndWindowClose() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(
                () -> {
                    try {
                        UiTheme.install();
                        DatabaseConnection database =
                                new DatabaseConnection(temporary.resolve("missing.properties"));
                        MainFrame menu = new MainFrame(database, new User(-1, "NavigationTest"));
                        menu.setVisible(true);
                        openAndCheck(
                                menu,
                                button(menu, "Lịch sử của tôi"),
                                ResultsDialog.class,
                                dialog -> button(dialog, "Đóng").doClick(0));
                        openAndCheck(
                                menu,
                                button(menu, "Bảng xếp hạng"),
                                ResultsDialog.class,
                                dialog ->
                                        dialog.dispatchEvent(
                                                new WindowEvent(
                                                        dialog, WindowEvent.WINDOW_CLOSING)));
                    } finally {
                        closeScreens();
                    }
                });
    }

    private <T extends JDialog> void openAndCheck(
            MainFrame menu, JButton action, Class<T> type, Consumer<T> close) {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        AtomicReference<T> opened = new AtomicReference<>();
        // setVisible của dialog modal mở vòng lặp sự kiện lồng nhau, nên kiểm tra trong hàng đợi
        // EDT.
        SwingUtilities.invokeLater(
                () -> {
                    try {
                        T screen = visible(type);
                        opened.set(screen);
                        assertFalse(menu.isDisplayable(), "Menu cũ phải đóng khi mở form mới.");
                        assertSingleScreen(screen);
                        close.accept(screen);
                    } catch (Throwable ex) {
                        failure.set(ex);
                    } finally {
                        for (Window window : Window.getWindows())
                            if (type.isInstance(window)) window.dispose();
                    }
                });
        action.doClick(0);
        if (failure.get() != null) throw new AssertionError(failure.get());
        assertNotNull(opened.get());
        assertFalse(opened.get().isDisplayable(), "Form con phải giải phóng sau khi đóng.");
        assertSingleScreen(menu);
    }

    private static void assertSingleScreen(Window expected) {
        List<Window> visible =
                Arrays.stream(Window.getWindows())
                        .filter(
                                w ->
                                        w instanceof AuthFrame
                                                || w instanceof MainFrame
                                                || w instanceof GameFrame
                                                || w instanceof ResultsDialog)
                        .filter(Window::isShowing)
                        .toList();
        assertEquals(List.of(expected), visible, "Chỉ một màn hình ứng dụng được hiển thị.");
    }

    private static <T extends Window> T visible(Class<T> type) {
        return Arrays.stream(Window.getWindows())
                .filter(type::isInstance)
                .filter(Window::isShowing)
                .map(type::cast)
                .findFirst()
                .orElseThrow();
    }

    private static JButton button(Container parent, String text) {
        return descendants(parent).stream()
                .filter(JButton.class::isInstance)
                .map(JButton.class::cast)
                .filter(b -> text.equals(b.getText()))
                .findFirst()
                .orElseThrow();
    }

    private static List<Component> descendants(Container parent) {
        List<Component> children = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            children.add(child);
            if (child instanceof Container nested) children.addAll(descendants(nested));
        }
        return children;
    }

    private static void closeScreens() {
        for (Window window : Window.getWindows()) window.dispose();
    }
}
