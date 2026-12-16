package vn.edu.domin.ui;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import vn.edu.domin.data.AdminDAO;
import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.data.GameResultDAO;
import vn.edu.domin.data.UserDAO;
import vn.edu.domin.model.Difficulty;
import vn.edu.domin.model.User;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Opt-in. Chỉ ghi dữ liệu vào CSDL do_min_admin_test. */
class AdminIntegrationTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 1, 5, 12, 0);

    @Test
    @Timeout(40)
    void lockAndModerateOnIsolatedDatabase() throws Exception {
        Fixture fixture = Fixture.open();
        try (fixture) {
            assertThrows(IllegalArgumentException.class, () -> new AdminDAO(fixture.adminDatabase, fixture.player));
            fixture.admin.verifyAccess();
            var mismatchedName = new User(fixture.adminUser.id(), fixture.player.username(), User.Role.ADMIN);
            assertThrows(IllegalArgumentException.class,
                    new AdminDAO(fixture.adminDatabase, mismatchedName)::verifyAccess);
            assertEquals(User.Role.ADMIN, fixture.accounts.login(fixture.adminUser.username(), fixture.password)
                    .orElseThrow().role());

            var player = fixture.admin.players(fixture.player.username().toLowerCase(java.util.Locale.ROOT),
                    false, 0).rows();
            assertEquals(fixture.player.id(), player.get(0).id());
            assertThrows(IllegalArgumentException.class, () -> fixture.admin.setPlayerLocked(fixture.adminUser.id(), true));
            fixture.admin.setPlayerLocked(fixture.player.id(), true);
            assertTrue(fixture.accounts.login(fixture.player.username(), "BadPassword".toCharArray()).isEmpty());
            assertEquals("Tài khoản đã bị khóa.", assertThrows(IllegalArgumentException.class,
                    () -> fixture.accounts.login(fixture.player.username(), fixture.password)).getMessage());
            assertEquals(fixture.player.id(), fixture.admin.players(fixture.player.username(), true, 0).rows().get(0).id());
            fixture.admin.setPlayerLocked(fixture.player.id(), false);
            assertTrue(fixture.accounts.login(fixture.player.username(), fixture.password).isPresent());

            fixture.save(Difficulty.EASY, true, 9200, TIME);
            fixture.save(Difficulty.EASY, true, 14500, TIME.plusMinutes(1));
            fixture.save(Difficulty.EASY, false, 9200, TIME.minusMinutes(1));
            fixture.save(Difficulty.HARD, true, 9200, TIME.minusMinutes(2));
            var rows = fixture.admin.results("", fixture.player.id(), Difficulty.EASY, true, false, 0).rows();
            var fastest = rows.stream().filter(row -> row.durationMillis() == 9200).findFirst().orElseThrow();
            assertEquals(9200, fixture.rankTime());
            assertThrows(IllegalArgumentException.class, () -> fixture.admin.setRankHidden(fastest.id(), true, " "));
            fixture.admin.setRankHidden(fastest.id(), true, "Kiểm tra kết quả");
            assertEquals(14500, fixture.rankTime());
            assertEquals(4, fixture.games.history(fixture.player.id()).size());
            assertEquals("Kiểm tra kết quả",
                    fixture.admin.results("", fixture.player.id(), Difficulty.EASY, true, true, 0)
                            .rows().get(0).reason());
            fixture.admin.setRankHidden(fastest.id(), false, null);
            assertEquals(9200, fixture.rankTime());
            assertEquals(TIME, fixture.ranking().playedAt());
            assertTrue(fixture.admin.results("", fixture.player.id(), Difficulty.EASY, true, false, 0)
                    .rows().stream().allMatch(row -> row.reason() == null));
            var stats = fixture.admin.overview(Difficulty.EASY, TIME.toLocalDate(), TIME.toLocalDate());
            assertTrue(stats.wins() >= 2);
            assertTrue(stats.losses() >= 1);
            assertEquals(0, fixture.admin.overview(Difficulty.MEDIUM, LocalDate.of(2026, 1, 5),
                    LocalDate.of(2026, 1, 5)).wins());

            try (var app = fixture.playerDatabase.open(); var statement = app.createStatement()) {
                assertThrows(SQLException.class, () -> statement.executeUpdate(
                        "INSERT INTO users(username,password_hash,`role`) VALUES ('forbidden','hash','ADMIN')"));
                assertThrows(SQLException.class, () -> statement.executeUpdate(
                        "UPDATE game_results SET rank_hidden=TRUE WHERE id=" + fastest.id()));
                assertThrows(SQLException.class, () -> statement.executeUpdate(
                        "INSERT INTO game_results(game_id,user_id,difficulty,won,duration_ms,played_at,rank_hidden)"
                        + " VALUES ('" + UUID.randomUUID() + "'," + fixture.player.id()
                        + ",'EASY',TRUE,1,'2026-01-05 00:00:00',TRUE)"));
            }
            try (var admin = fixture.adminDatabase.open(); var statement = admin.createStatement()) {
                assertThrows(SQLException.class, () -> statement.executeQuery("SELECT password_hash FROM users"));
                assertThrows(SQLException.class, () -> statement.executeUpdate(
                        "UPDATE users SET `role`='ADMIN' WHERE id=" + fixture.player.id()));
            }
            fixture.setRole(fixture.adminUser, User.Role.PLAYER);
            assertThrows(IllegalArgumentException.class, fixture.admin::verifyAccess);
            assertThrows(IllegalArgumentException.class, () -> fixture.admin.setRankHidden(fastest.id(), true, "Lý do"));
        }
    }

    @Test
    @Timeout(35)
    void sharedLoginOpensAdminTabsAndLogoutReturnsToLogin() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        try (var fixture = Fixture.open()) {
            fixture.save(Difficulty.EASY, true, 9200, TIME);
            String previous = System.getProperty("domin.admin.config");
            System.setProperty("domin.admin.config", System.getProperty("domin.adminTest.admin"));
            try {
                SwingUtilities.invokeAndWait(() -> {
                    UiTheme.install();
                    AuthFrame frame = new AuthFrame(fixture.playerDatabase);
                    frame.setVisible(true);
                    ((JTextField) named(frame, "login.username")).setText(fixture.adminUser.username());
                    ((JPasswordField) named(frame, "login.password")).setText(String.valueOf(fixture.password));
                    frame.getRootPane().getDefaultButton().doClick(0);
                });
                AdminFrame frame = waitForWindow(AdminFrame.class);
                SwingUtilities.invokeAndWait(() -> {
                    var tabs = (JTabbedPane) named(frame, "admin.tabs");
                    assertEquals(List.of("Tổng quan", "Người chơi", "Kết quả ván chơi"),
                            List.of(tabs.getTitleAt(0), tabs.getTitleAt(1), tabs.getTitleAt(2)));
                });
                waitForLogout(frame);
                SwingUtilities.invokeAndWait(() -> ((JTabbedPane) named(frame, "admin.tabs")).setSelectedIndex(1));
                waitForLogout(frame);
                SwingUtilities.invokeAndWait(() -> {
                    JTable table = (JTable) named(frame, "admin.players");
                    int row = 0;
                    while (row < table.getRowCount() && !fixture.player.username().equals(table.getValueAt(row, 0))) row++;
                    assertTrue(row < table.getRowCount(), "Không tìm thấy người chơi thử nghiệm.");
                    table.setRowSelectionInterval(row, row);
                    var history = children(frame).stream()
                            .filter(JButton.class::isInstance)
                            .map(JButton.class::cast)
                            .filter(button -> "Xem lịch sử".equals(button.getText()))
                            .findFirst()
                            .orElseThrow();
                    assertTrue(history.isEnabled());
                    history.doClick(0);
                });
                JButton logout = waitForLogout(frame);
                SwingUtilities.invokeAndWait(() -> {
                    JTable table = (JTable) named(frame, "admin.results");
                    assertEquals(1, table.getRowCount());
                    assertEquals(fixture.player.username(), table.getValueAt(0, 0));
                    assertEquals(9200L, table.getValueAt(0, 3));
                });
                SwingUtilities.invokeAndWait(() -> logout.doClick(0));
                waitForWindow(AuthFrame.class);
            } finally {
                SwingUtilities.invokeAndWait(() -> {
                    for (Window window : Window.getWindows()) window.dispose();
                });
                if (previous == null) System.clearProperty("domin.admin.config");
                else System.setProperty("domin.admin.config", previous);
            }
        }
    }

    private static <T extends Window> T waitForWindow(Class<T> type) throws Exception {
        AtomicReference<T> found = new AtomicReference<>();
        for (int i = 0; i < 80; i++) {
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows())
                    if (type.isInstance(window) && window.isShowing()) found.set(type.cast(window));
            });
            if (found.get() != null) return found.get();
            Thread.sleep(100);
        }
        return fail("Không mở được " + type.getSimpleName());
    }

    private static JButton waitForLogout(AdminFrame frame) throws Exception {
        AtomicReference<JButton> found = new AtomicReference<>();
        for (int i = 0; i < 80; i++) {
            SwingUtilities.invokeAndWait(() -> {
                for (Component component : children(frame))
                    if (component instanceof JButton button && "Đăng xuất".equals(button.getText())
                            && button.isEnabled()) found.set(button);
            });
            if (found.get() != null) return found.get();
            Thread.sleep(100);
        }
        return fail("Nút Đăng xuất chưa sẵn sàng.");
    }

    private static Component named(Container container, String name) {
        return children(container).stream().filter(c -> name.equals(c.getName())).findFirst().orElseThrow();
    }

    private static List<Component> children(Container container) {
        List<Component> all = new ArrayList<>();
        for (Component component : container.getComponents()) {
            all.add(component);
            if (component instanceof Container nested) all.addAll(children(nested));
        }
        return all;
    }

    private static final class Fixture implements AutoCloseable {
        private final DatabaseConnection operator, playerDatabase, adminDatabase;
        private final UserDAO accounts;
        private final GameResultDAO games;
        private final User player, adminUser;
        private final AdminDAO admin;
        private final char[] password = UUID.randomUUID().toString().toCharArray();

        static Fixture open() throws SQLException {
            String operator = System.getProperty("domin.adminTest.operator");
            assumeTrue(operator != null, "Cần cấu hình MariaDB/MySQL thử nghiệm riêng.");
            return new Fixture(new DatabaseConnection(Path.of(operator)),
                    new DatabaseConnection(Path.of(System.getProperty("domin.adminTest.player"))),
                    new DatabaseConnection(Path.of(System.getProperty("domin.adminTest.admin"))));
        }

        private Fixture(DatabaseConnection operator, DatabaseConnection playerDatabase,
                        DatabaseConnection adminDatabase) throws SQLException {
            this.operator = operator;
            this.playerDatabase = playerDatabase;
            this.adminDatabase = adminDatabase;
            for (var database : List.of(operator, playerDatabase, adminDatabase)) {
                try (var connection = database.open(); var statement = connection.createStatement();
                        var rows = statement.executeQuery("SELECT DATABASE()")) {
                    assertTrue(rows.next());
                    assertEquals("do_min_admin_test", rows.getString(1));
                }
            }
            accounts = new UserDAO(playerDatabase);
            games = new GameResultDAO(playerDatabase);
            String suffix = UUID.randomUUID().toString().substring(0, 8);
            player = accounts.register("Player_" + suffix, password);
            assertEquals(User.Role.PLAYER, player.role());
            var adminCandidate = accounts.register("Admin_" + suffix, password);
            setRole(adminCandidate, User.Role.ADMIN);
            adminUser = accounts.login(adminCandidate.username(), password).orElseThrow();
            admin = new AdminDAO(adminDatabase, adminUser);
        }

        private void setRole(User user, User.Role role) throws SQLException {
            try (var connection = operator.open();
                    var statement = connection.prepareStatement("UPDATE users SET `role`=? WHERE id=?")) {
                statement.setString(1, role.name());
                statement.setLong(2, user.id());
                assertEquals(1, statement.executeUpdate());
            }
        }

        private void save(Difficulty difficulty, boolean won, long ms, LocalDateTime time) throws SQLException {
            games.save(UUID.randomUUID().toString(), player.id(), difficulty, won, ms, time);
        }

        private vn.edu.domin.model.GameResult ranking() throws SQLException {
            return games.leaderboard(Difficulty.EASY).stream()
                    .filter(row -> row.username().equals(player.username())).findFirst().orElseThrow();
        }

        private long rankTime() throws SQLException {
            return ranking().durationMillis();
        }

        @Override public void close() throws SQLException {
            java.util.Arrays.fill(password, '\0');
            try (var connection = operator.open();
                    var results = connection.prepareStatement("DELETE FROM game_results WHERE user_id=?");
                    var users = connection.prepareStatement("DELETE FROM users WHERE id IN (?, ?)")) {
                results.setLong(1, player.id());
                results.executeUpdate();
                users.setLong(1, player.id());
                users.setLong(2, adminUser.id());
                users.executeUpdate();
            }
        }
    }
}
